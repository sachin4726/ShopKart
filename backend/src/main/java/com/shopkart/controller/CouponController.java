package com.shopkart.controller;

import com.shopkart.dto.CouponRequest;
import com.shopkart.dto.CouponValidateRequest;
import com.shopkart.entity.Coupon;
import com.shopkart.repository.CouponRepository;
import com.shopkart.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CouponController {
    private final CouponRepository coupons;
    private final CouponService couponService;

    public CouponController(CouponRepository coupons, CouponService couponService) {
        this.coupons = coupons;
        this.couponService = couponService;
    }

    @GetMapping("/coupons/active")
    public List<Coupon> activeCoupons() {
        LocalDate today = LocalDate.now();
        return coupons.findByActiveTrueOrderByIdDesc().stream()
                .filter(c -> c.getExpiryDate() == null || !today.isAfter(c.getExpiryDate()))
                .filter(c -> c.getUsageLimit() == null || c.getUsedCount() < c.getUsageLimit())
                .toList();
    }

    @PostMapping("/coupons/validate")
    public Map<String, Object> validate(@Valid @RequestBody CouponValidateRequest r) {
        CouponService.CouponApplication app = couponService.validateAndCalculate(r.code(), r.subtotal());
        BigDecimal finalSubtotal = r.subtotal().subtract(app.discount());
        return Map.of(
                "valid", true,
                "code", app.coupon().getCode(),
                "description", app.coupon().getDescription() != null ? app.coupon().getDescription() : "",
                "discount", app.discount(),
                "finalSubtotal", finalSubtotal
        );
    }

    @GetMapping("/admin/coupons")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Coupon> allAdmin() {
        return coupons.findAllByOrderByIdDesc();
    }

    @PostMapping("/admin/coupons")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Coupon> create(@Valid @RequestBody CouponRequest r) {
        String code = r.code().trim().toUpperCase();
        if (coupons.findByCodeIgnoreCase(code).isPresent()) {
            throw new IllegalArgumentException("Coupon code already exists");
        }
        Coupon c = new Coupon();
        c.setCode(code);
        c.setDescription(r.description());
        c.setDiscountType(r.discountType());
        c.setDiscountValue(r.discountValue());
        c.setMinOrderAmount(r.minOrderAmount() != null ? r.minOrderAmount() : BigDecimal.ZERO);
        c.setMaxDiscountAmount(r.maxDiscountAmount());
        c.setExpiryDate(r.expiryDate());
        c.setUsageLimit(r.usageLimit());
        c.setActive(r.active() == null || r.active());
        return ResponseEntity.status(HttpStatus.CREATED).body(coupons.save(c));
    }

    @PatchMapping("/admin/coupons/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public Coupon toggle(@PathVariable Long id) {
        Coupon c = coupons.findById(id).orElseThrow();
        c.setActive(!c.isActive());
        return coupons.save(c);
    }

    @DeleteMapping("/admin/coupons/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        coupons.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
