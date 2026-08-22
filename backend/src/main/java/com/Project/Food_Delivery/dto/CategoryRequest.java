package com.Project.Food_Delivery.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank @Size(max = 100) private String name;
    @Size(max = 500) private String description;
    @Size(max = 500) private String imageUrl;
    @NotNull @Min(0) private Integer displayOrder = 0;
}