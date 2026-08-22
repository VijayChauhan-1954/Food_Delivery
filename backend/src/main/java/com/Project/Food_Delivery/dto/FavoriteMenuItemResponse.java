package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.FoodType;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteMenuItemResponse {

    private Long menuItemId;
    private Long restaurantId;

    private String restaurantName;
    private String name;
    private String description;

    private BigDecimal price;
    private BigDecimal discountPrice;

    private FoodType foodType;

    private String imageUrl;

    private Boolean available;
    private Boolean popular;
}