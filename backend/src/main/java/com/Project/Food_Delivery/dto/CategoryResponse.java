package com.Project.Food_Delivery.dto;

import lombok.Builder;
import lombok.Data;

@Data 
@Builder
public class CategoryResponse {
    private Long id;
    private Long restaurantId;
    private String name;
    private String description;
    private String imageUrl;
    private Integer displayOrder;
    private Boolean active;
}