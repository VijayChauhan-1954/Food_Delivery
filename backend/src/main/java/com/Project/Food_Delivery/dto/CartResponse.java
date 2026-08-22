package com.Project.Food_Delivery.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartResponse {
    private Long id,restaurantId;
    private String restaurantName;
    private BigDecimal subtotal,deliveryFee,discount,totalAmount;
    private List<CartItemResponse> items;
}