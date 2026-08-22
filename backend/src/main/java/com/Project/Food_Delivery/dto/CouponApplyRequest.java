package com.Project.Food_Delivery.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponApplyRequest {
    @NotBlank
    private String code;
    @NotNull @DecimalMin("0.00")
    private BigDecimal orderAmount;
}