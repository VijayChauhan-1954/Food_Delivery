package com.Project.Food_Delivery.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class CouponApplyResponse {
    private String code;
    private BigDecimal orderAmount;
    private BigDecimal discount;
    private BigDecimal payableAmount;
}