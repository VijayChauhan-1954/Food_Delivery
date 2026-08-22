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
public class AdminOrderResponse {
    private Long id;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private Long restaurantId;
    private String restaurantName;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal discount;
    private BigDecimal totalAmount;
    private LocalDateTime placedAt;
    private List<OrderItemResponse> items;
}