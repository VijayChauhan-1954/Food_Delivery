package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService s;

    @GetMapping
    public ResponseEntity<CartResponse> get(Authentication a) {
        return ResponseEntity.ok(s.getCart(a.getName()));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> add(
            @Valid @RequestBody CartItemRequest r,
            Authentication a
    ) {
        return ResponseEntity.ok(s.addItem(r, a.getName()));
    }

    @PutMapping("/items/{menuItemId}")
    public ResponseEntity<CartResponse> update(
            @PathVariable("menuItemId") Long menuItemId,
            @RequestParam("quantity") Integer quantity,
            Authentication a
    ) {
        return ResponseEntity.ok(
                s.updateItem(menuItemId, quantity, a.getName())
        );
    }

    @DeleteMapping("/items/{menuItemId}")
    public ResponseEntity<CartResponse> remove(
            @PathVariable("menuItemId") Long menuItemId,
            Authentication a
    ) {
        return ResponseEntity.ok(
                s.removeItem(menuItemId, a.getName())
        );
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(Authentication a) {
        s.clearCart(a.getName());
        return ResponseEntity.noContent().build();
    }
}