package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService s;

    @PostMapping
    public ResponseEntity<AddressResponse> create(
            @Valid @RequestBody AddressRequest r,
            Authentication a
    ) {
        return ResponseEntity.ok(s.create(r, a.getName()));
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> all(Authentication a) {
        return ResponseEntity.ok(s.getAll(a.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponse> get(
            @PathVariable("id") Long id,
            Authentication a
    ) {
        return ResponseEntity.ok(s.get(id, a.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody AddressRequest r,
            Authentication a
    ) {
        return ResponseEntity.ok(s.update(id, r, a.getName()));
    }

    @PatchMapping("/{id}/default")
    public ResponseEntity<AddressResponse> def(
            @PathVariable("id") Long id,
            Authentication a
    ) {
        return ResponseEntity.ok(s.setDefault(id, a.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id,
            Authentication a
    ) {
        s.delete(id, a.getName());
        return ResponseEntity.noContent().build();
    }
}