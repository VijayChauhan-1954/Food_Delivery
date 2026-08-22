package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.OrderStatus;
import com.Project.Food_Delivery.entity.PaymentMethod;
import com.Project.Food_Delivery.entity.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private Long restaurantId;
    private String restaurantName;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal discount;
    private BigDecimal totalAmount;
    private String customerNote;
    private LocalDateTime placedAt;
    private LocalDateTime deliveredAt;
    private List<OrderItemResponse> items;
}