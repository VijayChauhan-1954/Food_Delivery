package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.RestaurantTrackingResponse;
import com.Project.Food_Delivery.service.OrderTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderTrackingController {

    private final OrderTrackingService trackingService;

    @GetMapping("/{orderId}/tracking")
    public ResponseEntity<RestaurantTrackingResponse> track(
            @PathVariable("orderId") Long orderId,
            Authentication authentication) {

        return ResponseEntity.ok(
                trackingService.track(
                        orderId,
                        authentication.getName()
                )
        );
    }
}