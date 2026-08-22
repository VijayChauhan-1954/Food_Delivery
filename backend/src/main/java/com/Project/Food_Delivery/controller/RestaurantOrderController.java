package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.AdminOrderResponse;
import com.Project.Food_Delivery.entity.OrderStatus;
import com.Project.Food_Delivery.service.RestaurantOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurant/orders")
@RequiredArgsConstructor
public class RestaurantOrderController {

    private final RestaurantOrderService service;

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<AdminOrderResponse>> getOrders(
            @PathVariable("restaurantId") Long restaurantId,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getRestaurantOrders(
                        restaurantId,
                        authentication.getName()
                )
        );
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<AdminOrderResponse> updateStatus(
            @PathVariable("orderId") Long orderId,
            @RequestParam("status") OrderStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.updateStatus(
                        orderId,
                        status,
                        authentication.getName()
                )
        );
    }
}