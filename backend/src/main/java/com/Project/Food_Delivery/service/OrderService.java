package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.CheckoutRequest;
import com.Project.Food_Delivery.dto.OrderItemResponse;
import com.Project.Food_Delivery.dto.OrderResponse;
import com.Project.Food_Delivery.entity.*;
import com.Project.Food_Delivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final NotificationService notificationService;
    private final CouponService couponService;

    @Transactional
    public OrderResponse checkout(CheckoutRequest request, String email) {
        User user = findUser(email);

        Cart cart = cartRepository.findByUserAndActiveTrue(user)
                .orElseThrow(() -> new IllegalArgumentException("Cart is empty"));

        List<CartItem> cartItems = cartItemRepository.findByCart(cart);
        if (cartItems.isEmpty())
            throw new IllegalArgumentException("Cart is empty");

        Restaurant restaurant = cart.getRestaurant();
        if (restaurant == null || !Boolean.TRUE.equals(restaurant.getActive()))
            throw new IllegalArgumentException("Restaurant is not active");

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            MenuItem menuItem = cartItem.getMenuItem();

            if (!Boolean.TRUE.equals(menuItem.getActive()) ||
                    !Boolean.TRUE.equals(menuItem.getAvailable())) {
                throw new IllegalArgumentException(
                        "Menu item is unavailable: " + menuItem.getName()
                );
            }

            subtotal = subtotal.add(cartItem.getTotalPrice());
        }

        BigDecimal deliveryFee = restaurant.getDeliveryFee() == null
                ? BigDecimal.ZERO : restaurant.getDeliveryFee();

        BigDecimal discount = cart.getDiscount() == null
                ? BigDecimal.ZERO : cart.getDiscount();

        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            discount = couponService.calculate(
                    couponService.findCoupon(request.getCouponCode()),
                    subtotal
            );
        }

        BigDecimal total = subtotal.add(deliveryFee).subtract(discount);

        if (total.compareTo(BigDecimal.ZERO) < 0)
            total = BigDecimal.ZERO;

        String orderNumber = generateOrderNumber();

        CustomerOrder order = CustomerOrder.builder()
                .orderNumber(orderNumber)
                .user(user)
                .restaurant(restaurant)
                .status(OrderStatus.PLACED)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(request.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY
                        ? PaymentStatus.PENDING : PaymentStatus.PENDING)
                .subtotal(subtotal)
                .deliveryFee(deliveryFee)
                .discount(discount)
                .totalAmount(total)
                .customerNote(request.getCustomerNote())
                .couponCode(request.getCouponCode() == null ? null : request.getCouponCode().trim().toUpperCase())
                .placedAt(LocalDateTime.now())
                .build();

        order = orderRepository.save(order);

        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            couponService.consume(request.getCouponCode(), subtotal);
        }

        notificationService.create(user, NotificationType.ORDER_PLACED,
                "Order placed", "Your QuickBite order " + order.getOrderNumber() + " has been placed.", order.getId());

        for (CartItem cartItem : cartItems) {
            MenuItem menuItem = cartItem.getMenuItem();

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .itemName(menuItem.getName())
                    .itemImageUrl(menuItem.getImageUrl())
                    .unitPrice(cartItem.getUnitPrice())
                    .quantity(cartItem.getQuantity())
                    .totalPrice(cartItem.getTotalPrice())
                    .build();

            orderItemRepository.save(orderItem);
        }

        PaymentTransaction payment = PaymentTransaction.builder()
                .order(order)
                .transactionReference("TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase())
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.PENDING)
                .amount(total)
                .provider(request.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY
                        ? "CASH_ON_DELIVERY" : "PAYMENT_GATEWAY_PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        paymentTransactionRepository.save(payment);

        cartItemRepository.deleteByCart(cart);
        cart.setRestaurant(null);
        cart.setSubtotal(BigDecimal.ZERO);
        cart.setDeliveryFee(BigDecimal.ZERO);
        cart.setDiscount(BigDecimal.ZERO);
        cart.setTotalAmount(BigDecimal.ZERO);
        cartRepository.save(cart);

        return mapOrder(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> myOrders(String email) {
        User user = findUser(email);
        return orderRepository.findByUserOrderByPlacedAtDesc(user)
                .stream()
                .map(this::mapOrder)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id, String email) {
        User user = findUser(email);

        CustomerOrder order = orderRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        return mapOrder(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByNumber(String orderNumber, String email) {
        User user = findUser(email);

        CustomerOrder order = orderRepository.findByOrderNumberAndUser(orderNumber, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        return mapOrder(order);
    }

    @Transactional
    public OrderResponse cancelOrder(Long id, String email) {
        User user = findUser(email);

        CustomerOrder order = orderRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getStatus() == OrderStatus.DELIVERED ||
                order.getStatus() == OrderStatus.CANCELLED ||
                order.getStatus() == OrderStatus.OUT_FOR_DELIVERY) {
            throw new IllegalArgumentException("This order cannot be cancelled now");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());

        PaymentTransaction payment = paymentTransactionRepository.findByOrder(order)
                .orElse(null);

        if (payment != null && payment.getStatus() == PaymentStatus.SUCCESS) {
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentTransactionRepository.save(payment);
        }

        order.setPaymentStatus(payment == null
                ? order.getPaymentStatus()
                : payment.getStatus());

        order = orderRepository.save(order);
        notificationService.create(user, NotificationType.ORDER_STATUS,
                "Order cancelled", "Your QuickBite order " + order.getOrderNumber() + " was cancelled.", order.getId());
        return mapOrder(order);
    }

    private String generateOrderNumber() {
        return "QB" + System.currentTimeMillis()
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private User findUser(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("User email is required");

        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private OrderResponse mapOrder(CustomerOrder order) {
        List<OrderItemResponse> items = orderItemRepository.findByOrder(order)
                .stream()
                .map(this::mapItem)
                .toList();

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .restaurantId(order.getRestaurant().getId())
                .restaurantName(order.getRestaurant().getName())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .subtotal(order.getSubtotal())
                .deliveryFee(order.getDeliveryFee())
                .discount(order.getDiscount())
                .totalAmount(order.getTotalAmount())
                .customerNote(order.getCustomerNote())
                .placedAt(order.getPlacedAt())
                .deliveredAt(order.getDeliveredAt())
                .items(items)
                .build();
    }

    private OrderItemResponse mapItem(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItem().getId())
                .itemName(item.getItemName())
                .itemImageUrl(item.getItemImageUrl())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .totalPrice(item.getTotalPrice())
                .build();
    }
}