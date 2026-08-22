package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.PaymentMethod;
import com.Project.Food_Delivery.entity.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
    private Long transactionId;
    private String transactionReference;
    private String orderNumber;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private BigDecimal amount;
    private String provider;
    private String failureReason;
}