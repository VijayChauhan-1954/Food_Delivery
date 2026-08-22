package com.Project.Food_Delivery.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressResponse {

    private Long id;

    private String fullName;
    private String phone;
    private String addressLine;
    private String landmark;
    private String city;
    private String state;
    private String postalCode;
    private String addressType;

    private Boolean defaultAddress;
    private Boolean active;
}