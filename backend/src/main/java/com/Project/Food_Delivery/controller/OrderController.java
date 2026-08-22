package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.CheckoutRequest;
import com.Project.Food_Delivery.dto.OrderResponse;
import com.Project.Food_Delivery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            @Valid @RequestBody CheckoutRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.checkout(request, authentication.getName())
        );
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> myOrders(
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.myOrders(authentication.getName())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable("id") Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getOrder(id, authentication.getName())
        );
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderResponse> getOrderByNumber(
            @PathVariable("orderNumber") String orderNumber,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getOrderByNumber(
                        orderNumber,
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable("id") Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.cancelOrder(id, authentication.getName())
        );
    }
}