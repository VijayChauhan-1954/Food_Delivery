package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @PostMapping("/apply")
    public CouponApplyResponse apply(@Valid @RequestBody CouponApplyRequest request) {
        return couponService.apply(request);
    }
}