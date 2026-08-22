package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.NotificationType;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationResponse {
    private Long id;
    private NotificationType type;
    private String title;
    private String message;
    private Long orderId;
    private Boolean read;
    private LocalDateTime createdAt;
}