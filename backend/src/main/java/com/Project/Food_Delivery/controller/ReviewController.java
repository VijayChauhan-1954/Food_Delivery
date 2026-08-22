package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/api/customer/orders/{orderId}/review")
    public ResponseEntity<ReviewResponse> create(
            @PathVariable("orderId") Long orderId,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                reviewService.create(orderId, request, authentication.getName())
        );
    }

    @GetMapping("/api/restaurants/{restaurantId}/reviews")
    public Page<ReviewResponse> restaurantReviews(
            @PathVariable("restaurantId") Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return reviewService.restaurantReviews(restaurantId, page, size);
    }
}