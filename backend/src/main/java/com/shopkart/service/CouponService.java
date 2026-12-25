package com.shopkart.service;

import com.shopkart.entity.Coupon;
import com.shopkart.entity.DiscountType;
import com.shopkart.repository.CouponRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
public class CouponService {
    private final CouponRepository coupons;

    public CouponService(CouponRepository coupons) {
        this.coupons = coupons;
    }

    public record CouponApplication(Coupon coupon, BigDecimal discount) {}

    public CouponApplication validateAndCalculate(String code, BigDecimal subtotal) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Please enter a coupon code");
        }
        Coupon coupon = coupons.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid coupon code"));

        if (!coupon.isActive()) {
            throw new IllegalArgumentException("This coupon is currently inactive");
        }
        if (coupon.getExpiryDate() != null && LocalDate.now().isAfter(coupon.getExpiryDate())) {
            throw new IllegalArgumentException("This coupon has expired");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new IllegalArgumentException("Coupon usage limit has been reached");
        }
        BigDecimal minOrder = coupon.getMinOrderAmount() != null ? coupon.getMinOrderAmount() : BigDecimal.ZERO;
        if (subtotal.compareTo(minOrder) < 0) {
            throw new IllegalArgumentException("Minimum order of ₹" + minOrder.stripTrailingZeros().toPlainString() + " required for " + coupon.getCode());
        }

        BigDecimal discount;
        if (coupon.getDiscountType() == DiscountType.PERCENT) {
            discount = subtotal.multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                discount = coupon.getMaxDiscountAmount();
            }
        } else {
            discount = coupon.getDiscountValue();
        }
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return new CouponApplication(coupon, discount);
    }
}
