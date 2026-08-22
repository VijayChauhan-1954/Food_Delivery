package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurant-owner")
@RequiredArgsConstructor
public class RestaurantOwnerController {

    private final RestaurantService service;

    @GetMapping("/restaurants")
    public ResponseEntity<?> myRestaurants(Authentication authentication) {
        return ResponseEntity.ok(
                service.myRestaurants(authentication.getName())
        );
    }

    @PostMapping("/restaurants")
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody RestaurantRequest request,
            Authentication authentication) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createRestaurant(
                        request,
                        authentication.getName()
                ));
    }

    @PutMapping("/restaurants/{id}")
    public RestaurantResponse updateRestaurant(
            @PathVariable("id") Long id,
            @Valid @RequestBody RestaurantRequest request,
            Authentication authentication) {

        return service.updateRestaurant(
                id,
                request,
                authentication.getName()
        );
    }

    @DeleteMapping("/restaurants/{id}")
    public ResponseEntity<Void> deleteRestaurant(
            @PathVariable("id") Long id,
            Authentication authentication) {

        service.deleteRestaurant(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restaurants/{restaurantId}/categories")
    public ResponseEntity<?> myCategories(
            @PathVariable("restaurantId") Long restaurantId,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.myCategories(
                        restaurantId,
                        authentication.getName()
                )
        );
    }

    @PostMapping("/restaurants/{restaurantId}/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @PathVariable("restaurantId") Long restaurantId,
            @Valid @RequestBody CategoryRequest request,
            Authentication authentication) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createCategory(
                        restaurantId,
                        request,
                        authentication.getName()
                ));
    }

    @PutMapping("/categories/{categoryId}")
    public CategoryResponse updateCategory(
            @PathVariable("categoryId") Long categoryId,
            @Valid @RequestBody CategoryRequest request,
            Authentication authentication) {

        return service.updateCategory(
                categoryId,
                request,
                authentication.getName()
        );
    }

    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable("categoryId") Long categoryId,
            Authentication authentication) {

        service.deleteCategory(
                categoryId,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<?> myMenu(
            @PathVariable("restaurantId") Long restaurantId,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.myMenu(
                        restaurantId,
                        authentication.getName()
                )
        );
    }

    @PostMapping("/restaurants/{restaurantId}/menu-items")
    public ResponseEntity<MenuItemResponse> createMenuItem(
            @PathVariable("restaurantId") Long restaurantId,
            @Valid @RequestBody MenuItemRequest request,
            Authentication authentication) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createMenuItem(
                        restaurantId,
                        request,
                        authentication.getName()
                ));
    }

    @PutMapping("/menu-items/{menuItemId}")
    public MenuItemResponse updateMenuItem(
            @PathVariable("menuItemId") Long menuItemId,
            @Valid @RequestBody MenuItemRequest request,
            Authentication authentication) {

        return service.updateMenuItem(
                menuItemId,
                request,
                authentication.getName()
        );
    }

    @DeleteMapping("/menu-items/{menuItemId}")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable("menuItemId") Long menuItemId,
            Authentication authentication) {

        service.deleteMenuItem(
                menuItemId,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}