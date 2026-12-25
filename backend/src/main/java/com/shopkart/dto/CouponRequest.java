package com.shopkart.dto;

import com.shopkart.entity.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CouponRequest(
    @NotBlank String code,
    String description,
    @NotNull DiscountType discountType,
    @NotNull @DecimalMin("0.01") BigDecimal discountValue,
    BigDecimal minOrderAmount,
    BigDecimal maxDiscountAmount,
    LocalDate expiryDate,
    Integer usageLimit,
    Boolean active
) {}
