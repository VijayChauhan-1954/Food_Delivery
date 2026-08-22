package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.FoodType;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class MenuItemResponse {
    private Long id;
    private Long restaurantId;
    private Long categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private FoodType foodType;
    private String imageUrl;
    private Integer preparationTimeMinutes;
    private Boolean available;
    private Boolean active;
    private Boolean popular;
    private Integer totalOrders;
}