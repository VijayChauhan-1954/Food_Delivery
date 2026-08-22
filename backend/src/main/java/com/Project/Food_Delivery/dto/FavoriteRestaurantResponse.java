package com.Project.Food_Delivery.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteRestaurantResponse {

    private Long restaurantId;
    private String restaurantName;
    private String imageUrl;
    private String cuisine;

    private Integer averageDeliveryTime;
    private BigDecimal deliveryFee;
}