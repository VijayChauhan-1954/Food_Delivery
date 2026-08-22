package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.FoodType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItemRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    @DecimalMin("0.01")
    private BigDecimal discountPrice;

    @NotNull
    private FoodType foodType = FoodType.VEG;

    @Size(max = 500)
    private String imageUrl;

    @NotNull
    @Min(1)
    @Max(240)
    private Integer preparationTimeMinutes = 20;

    @NotNull
    private Boolean available = true;

    @NotNull
    private Boolean popular = false;

    private Long categoryId;
}