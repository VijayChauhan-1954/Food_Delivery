package com.Project.Food_Delivery.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryPartnerResponse {
    private Long id;
    private Long userId;
    private String email;
    private String phone;
    private String vehicleType;
    private String vehicleNumber;
    private Boolean available;
    private Boolean active;
}