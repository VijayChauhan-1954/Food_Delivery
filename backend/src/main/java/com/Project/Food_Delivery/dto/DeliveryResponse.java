package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.DeliveryStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryResponse {
    private Long id;
    private Long orderId;
    private String orderNumber;
    private Long deliveryPartnerId;
    private String deliveryPartnerEmail;
    private DeliveryStatus status;
    private LocalDateTime assignedAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime outForDeliveryAt;
    private LocalDateTime deliveredAt;
    private String deliveryNote;
}