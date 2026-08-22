package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.RestaurantTrackingResponse;
import com.Project.Food_Delivery.entity.CustomerOrder;
import com.Project.Food_Delivery.entity.OrderStatus;
import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.repository.CustomerOrderRepository;
import com.Project.Food_Delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderTrackingService {

    private final CustomerOrderRepository orderRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public RestaurantTrackingResponse track(
            Long orderId,
            String email) {

        User user = findUser(email);

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found"
                        )
                );

        verifyOwner(order, user);

        return map(order);
    }

    private User findUser(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "User email is required"
            );
        }

        return userRepository
                .findByEmail(email.toLowerCase().trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"
                        )
                );
    }

    private void verifyOwner(
            CustomerOrder order,
            User user) {

        if (order.getUser() == null) {
            throw new IllegalArgumentException(
                    "Order does not have a customer"
            );
        }

        if (order.getUser().getId() == null) {
            throw new IllegalArgumentException(
                    "Order customer information is invalid"
            );
        }

        if (!order.getUser()
                .getId()
                .equals(user.getId())) {

            throw new IllegalArgumentException(
                    "You cannot track this order"
            );
        }
    }

    private RestaurantTrackingResponse map(
            CustomerOrder order) {

        OrderStatus status = order.getStatus();

        boolean preparing =
                status == OrderStatus.PREPARING
                        || status == OrderStatus.OUT_FOR_DELIVERY
                        || status == OrderStatus.DELIVERED;

        boolean outForDelivery =
                status == OrderStatus.OUT_FOR_DELIVERY
                        || status == OrderStatus.DELIVERED;

        boolean delivered =
                status == OrderStatus.DELIVERED;

        boolean cancelled =
                status == OrderStatus.CANCELLED;

        String restaurantName = null;

        if (order.getRestaurant() != null) {
            restaurantName =
                    order.getRestaurant().getName();
        }

        return RestaurantTrackingResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .restaurantName(restaurantName)
                .currentStatus(status)
                .placed(status != null)
                .preparing(preparing)
                .outForDelivery(outForDelivery)
                .delivered(delivered)
                .cancelled(cancelled)
                .placedAt(order.getPlacedAt())
                .deliveredAt(order.getDeliveredAt())
                .build();
    }
}