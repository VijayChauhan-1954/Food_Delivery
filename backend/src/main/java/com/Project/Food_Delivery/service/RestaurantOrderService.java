package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.AdminOrderResponse;
import com.Project.Food_Delivery.dto.OrderItemResponse;
import com.Project.Food_Delivery.entity.*;
import com.Project.Food_Delivery.repository.CustomerOrderRepository;
import com.Project.Food_Delivery.repository.OrderItemRepository;
import com.Project.Food_Delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantOrderService {

    private final CustomerOrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> getRestaurantOrders(Long restaurantId, String email) {
        User owner = findUser(email);

        List<CustomerOrder> orders = orderRepository.findAll()
                .stream()
                .filter(order -> order.getRestaurant().getId().equals(restaurantId))
                .filter(order -> order.getRestaurant().getOwner().getId().equals(owner.getId()))
                .toList();

        return orders.stream().map(this::map).toList();
    }

    @Transactional
    public AdminOrderResponse updateStatus(
            Long orderId,
            OrderStatus newStatus,
            String email) {

        User owner = findUser(email);

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (!order.getRestaurant().getOwner().getId().equals(owner.getId()))
            throw new IllegalArgumentException("You are not the owner of this restaurant");

        validateRestaurantTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);

        notificationService.create(order.getUser(), NotificationType.ORDER_STATUS,
                "Order status updated", "Your order " + order.getOrderNumber() + " is now " + newStatus + ".", order.getId());

        if (newStatus == OrderStatus.DELIVERED)
            order.setDeliveredAt(java.time.LocalDateTime.now());

        if (newStatus == OrderStatus.CANCELLED)
            order.setCancelledAt(java.time.LocalDateTime.now());

        return map(orderRepository.save(order));
    }

    private void validateRestaurantTransition(OrderStatus current, OrderStatus next) {
        boolean valid =
                (current == OrderStatus.PLACED && (next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED)) ||
                (current == OrderStatus.PREPARING && (next == OrderStatus.OUT_FOR_DELIVERY || next == OrderStatus.CANCELLED)) ||
                (current == OrderStatus.OUT_FOR_DELIVERY && next == OrderStatus.DELIVERED);

        if (!valid) {
            throw new IllegalArgumentException(
                    "Invalid restaurant order transition: " + current + " -> " + next
            );
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private AdminOrderResponse map(CustomerOrder order) {
        List<OrderItemResponse> items = orderItemRepository.findByOrder(order)
                .stream()
                .map(this::mapItem)
                .toList();

        return AdminOrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getUser().getId())
                .customerName(order.getUser().getName())
                .customerEmail(order.getUser().getEmail())
                .restaurantId(order.getRestaurant().getId())
                .restaurantName(order.getRestaurant().getName())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .subtotal(order.getSubtotal())
                .deliveryFee(order.getDeliveryFee())
                .discount(order.getDiscount())
                .totalAmount(order.getTotalAmount())
                .placedAt(order.getPlacedAt())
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