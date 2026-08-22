package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.OrderStatus;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTrackingResponse {
    private Long orderId;
    private String orderNumber;
    private String restaurantName;
    private OrderStatus currentStatus;
    private boolean placed;
    private boolean preparing;
    private boolean outForDelivery;
    private boolean delivered;
    private boolean cancelled;
    private LocalDateTime placedAt;
    private LocalDateTime deliveredAt;
}