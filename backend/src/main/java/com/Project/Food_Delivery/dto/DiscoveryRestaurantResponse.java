package com.Project.Food_Delivery.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscoveryRestaurantResponse {
    private Long id;
    private String name;
    private String description;
    private String cuisine;
    private String imageUrl;
    private Integer averageDeliveryTime;
    private BigDecimal deliveryFee;
    private Boolean open;
}