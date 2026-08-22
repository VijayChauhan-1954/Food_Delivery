package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.CouponDiscountType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CouponRequest {
    @NotBlank @Size(max = 40)
    private String code;
    @NotNull
    private CouponDiscountType discountType;
    @NotNull @DecimalMin("0.01")
    private BigDecimal discountValue;
    @DecimalMin("0.00")
    private BigDecimal minimumOrderAmount;
    @DecimalMin("0.00")
    private BigDecimal maximumDiscount;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    @Min(0)
    private Integer usageLimit;
}