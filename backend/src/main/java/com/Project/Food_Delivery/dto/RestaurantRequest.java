package com.Project.Food_Delivery.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RestaurantRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 1000)
    private String description;

    @Size(max = 150)
    private String cuisine;

    @Size(max = 500)
    private String imageUrl;

    @NotNull
    @Min(5)
    @Max(180)
    private Integer averageDeliveryTime = 30;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal deliveryFee = BigDecimal.ZERO;
}