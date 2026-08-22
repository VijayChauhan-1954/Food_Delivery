package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckoutRequest {

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @Size(max = 500, message = "Customer note cannot exceed 500 characters")
    private String customerNote;

    @Size(max = 40, message = "Coupon code cannot exceed 40 characters")
    private String couponCode;
}