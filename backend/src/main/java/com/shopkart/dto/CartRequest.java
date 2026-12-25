package com.shopkart.dto;
import jakarta.validation.constraints.*;
public record CartRequest(@NotNull Long productId, @Min(1) int quantity, String selectedSize) {}
