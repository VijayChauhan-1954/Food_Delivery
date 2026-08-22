package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.DiscoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/discovery")
@RequiredArgsConstructor
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    @GetMapping("/restaurants")
    public ResponseEntity<PageResponse<DiscoveryRestaurantResponse>> restaurants(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) Integer maxDeliveryTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        return ResponseEntity.ok(discoveryService.restaurants(
                keyword, cuisine, maxDeliveryTime, page, size
        ));
    }

    @GetMapping("/restaurants/{restaurantId}")
    public ResponseEntity<DiscoveryRestaurantResponse> restaurant(
            @PathVariable("restaurantId") Long restaurantId) {
        return ResponseEntity.ok(discoveryService.restaurant(restaurantId));
    }

    @GetMapping("/restaurants/popular")
    public ResponseEntity<List<RestaurantResponse>> popularRestaurants() {
        return ResponseEntity.ok(discoveryService.popularRestaurants());
    }

    @GetMapping("/restaurants/{restaurantId}/categories")
    public ResponseEntity<List<CategoryResponse>> categories(
            @PathVariable("restaurantId") Long restaurantId) {
        return ResponseEntity.ok(discoveryService.categories(restaurantId));
    }

    @GetMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<List<MenuItemResponse>> menu(
            @PathVariable("restaurantId") Long restaurantId) {
        return ResponseEntity.ok(discoveryService.menu(restaurantId));
    }

    @GetMapping("/restaurants/{restaurantId}/menu/search")
    public ResponseEntity<List<MenuItemResponse>> searchMenu(
            @PathVariable("restaurantId") Long restaurantId,
            @RequestParam("keyword") String keyword) {
        return ResponseEntity.ok(
                discoveryService.searchMenu(restaurantId, keyword)
        );
    }
}