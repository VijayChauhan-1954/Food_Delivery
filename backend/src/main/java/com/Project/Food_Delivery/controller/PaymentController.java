package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.PaymentResponse;
import com.Project.Food_Delivery.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<PaymentResponse> getPayment(
            @PathVariable("orderId") Long orderId,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getPayment(
                        orderId,
                        authentication.getName()
                )
        );
    }

    @PostMapping("/orders/{orderId}/confirm")
    public ResponseEntity<PaymentResponse> confirmPayment(
            @PathVariable("orderId") Long orderId,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.confirmPayment(
                        orderId,
                        authentication.getName()
                )
        );
    }

    @PostMapping("/orders/{orderId}/fail")
    public ResponseEntity<PaymentResponse> failPayment(
            @PathVariable("orderId") Long orderId,
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.failPayment(
                        orderId,
                        reason,
                        authentication.getName()
                )
        );
    }
}