package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.*;
import com.Project.Food_Delivery.entity.*;
import com.Project.Food_Delivery.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    @Transactional
    public CouponResponse create(CouponRequest request) {
        String code = normalize(request.getCode());
        if (couponRepository.existsByCodeIgnoreCase(code))
            throw new IllegalArgumentException("Coupon code already exists");

        validateDates(request.getValidFrom(), request.getValidUntil());

        if (request.getDiscountType() == CouponDiscountType.PERCENTAGE &&
                request.getDiscountValue().compareTo(new BigDecimal("100")) > 0)
            throw new IllegalArgumentException("Percentage discount cannot exceed 100");

        Coupon coupon = Coupon.builder()
                .code(code)
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .minimumOrderAmount(defaultZero(request.getMinimumOrderAmount()))
                .maximumDiscount(request.getMaximumDiscount())
                .validFrom(request.getValidFrom())
                .validUntil(request.getValidUntil())
                .usageLimit(request.getUsageLimit() == null ? 0 : request.getUsageLimit())
                .usedCount(0)
                .active(true)
                .build();

        return map(couponRepository.save(coupon));
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> all() {
        return couponRepository.findAll().stream().map(this::map).toList();
    }

    @Transactional
    public CouponResponse setActive(Long id, boolean active) {
        Coupon coupon = find(id);
        coupon.setActive(active);
        return map(couponRepository.save(coupon));
    }

    @Transactional
    public CouponApplyResponse apply(CouponApplyRequest request) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(normalize(request.getCode()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid coupon code"));

        BigDecimal discount = calculate(coupon, request.getOrderAmount());

        return CouponApplyResponse.builder()
                .code(coupon.getCode())
                .orderAmount(request.getOrderAmount())
                .discount(discount)
                .payableAmount(request.getOrderAmount().subtract(discount).max(BigDecimal.ZERO))
                .build();
    }

    @Transactional
    public BigDecimal consume(String code, BigDecimal orderAmount) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(normalize(code))
                .orElseThrow(() -> new IllegalArgumentException("Invalid coupon code"));

        BigDecimal discount = calculate(coupon, orderAmount);
        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);
        return discount;
    }

    @Transactional(readOnly = true)
    public Coupon findCoupon(String code) {
        return couponRepository.findByCodeIgnoreCase(normalize(code))
                .orElseThrow(() -> new IllegalArgumentException("Invalid coupon code"));
    }

    public BigDecimal calculate(Coupon coupon, BigDecimal orderAmount) {
        LocalDateTime now = LocalDateTime.now();

        if (!Boolean.TRUE.equals(coupon.getActive()))
            throw new IllegalArgumentException("Coupon is inactive");

        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom()))
            throw new IllegalArgumentException("Coupon is not active yet");

        if (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil()))
            throw new IllegalArgumentException("Coupon has expired");

        if (coupon.getUsageLimit() != null && coupon.getUsageLimit() > 0 &&
                coupon.getUsedCount() >= coupon.getUsageLimit())
            throw new IllegalArgumentException("Coupon usage limit reached");

        if (orderAmount.compareTo(defaultZero(coupon.getMinimumOrderAmount())) < 0)
            throw new IllegalArgumentException(
                    "Minimum order amount is " + coupon.getMinimumOrderAmount()
            );

        BigDecimal discount;
        if (coupon.getDiscountType() == CouponDiscountType.PERCENTAGE) {
            discount = orderAmount.multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        } else {
            discount = coupon.getDiscountValue();
        }

        if (coupon.getMaximumDiscount() != null &&
                discount.compareTo(coupon.getMaximumDiscount()) > 0)
            discount = coupon.getMaximumDiscount();

        return discount.min(orderAmount).setScale(2, RoundingMode.HALF_UP);
    }

    private Coupon find(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Coupon not found"));
    }

    private String normalize(String code) {
        return code.trim().toUpperCase();
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private void validateDates(LocalDateTime from, LocalDateTime until) {
        if (from != null && until != null && until.isBefore(from))
            throw new IllegalArgumentException("validUntil must be after validFrom");
    }

    private CouponResponse map(Coupon c) {
        return CouponResponse.builder()
                .id(c.getId()).code(c.getCode())
                .discountType(c.getDiscountType()).discountValue(c.getDiscountValue())
                .minimumOrderAmount(c.getMinimumOrderAmount())
                .maximumDiscount(c.getMaximumDiscount())
                .validFrom(c.getValidFrom()).validUntil(c.getValidUntil())
                .usageLimit(c.getUsageLimit()).usedCount(c.getUsedCount())
                .active(c.getActive()).build();
    }
}