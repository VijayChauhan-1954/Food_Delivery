package com.Project.Food_Delivery.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class RestaurantResponse {
    private Long id;
    private Long ownerId;
    private String name;
    private String description;
    private String cuisine;
    private String imageUrl;
    private Integer averageDeliveryTime;
    private BigDecimal deliveryFee;
    private Boolean open;
    private Boolean active;
    private Boolean approved;
}