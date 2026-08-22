package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final CouponService couponService;

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/restaurants/pending")
    public List<RestaurantResponse> pendingRestaurants() {
        return adminService.pendingRestaurants();
    }

    @PatchMapping("/restaurants/{id}/approval")
    public RestaurantResponse approval(
            @PathVariable("id") Long id,
            @RequestParam("approved") boolean approved) {
        return adminService.approveRestaurant(id, approved);
    }

    @PostMapping("/coupons")
    public ResponseEntity<CouponResponse> createCoupon(
            @Valid @RequestBody CouponRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(couponService.create(request));
    }

    @GetMapping("/coupons")
    public List<CouponResponse> coupons() {
        return couponService.all();
    }

    @PatchMapping("/coupons/{id}/active")
    public CouponResponse setCouponActive(
            @PathVariable("id") Long id,
            @RequestParam("active") boolean active) {
        return couponService.setActive(id, active);
    }
}