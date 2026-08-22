package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService s;

    @PostMapping("/restaurants/{id}")
    public ResponseEntity<Void> addR(
            @PathVariable("id") Long id,
            Authentication a
    ) {
        s.addRestaurant(id, a.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/restaurants/{id}")
    public ResponseEntity<Void> remR(
            @PathVariable("id") Long id,
            Authentication a
    ) {
        s.removeRestaurant(id, a.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<FavoriteRestaurantResponse>> restaurants(
            Authentication a
    ) {
        return ResponseEntity.ok(
                s.getFavoriteRestaurants(a.getName())
        );
    }

    @PostMapping("/menu-items/{id}")
    public ResponseEntity<Void> addM(
            @PathVariable("id") Long id,
            Authentication a
    ) {
        s.addMenuItem(id, a.getName());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/menu-items/{id}")
    public ResponseEntity<Void> remM(
            @PathVariable("id") Long id,
            Authentication a
    ) {
        s.removeMenuItem(id, a.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/menu-items")
    public ResponseEntity<List<FavoriteMenuItemResponse>> menu(
            Authentication a
    ) {
        return ResponseEntity.ok(
                s.getFavoriteMenuItems(a.getName())
        );
    }
}