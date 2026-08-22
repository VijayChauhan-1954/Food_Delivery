package com.Project.Food_Delivery.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReviewResponse {
    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private Long userId;
    private String userName;
    private Long orderId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}