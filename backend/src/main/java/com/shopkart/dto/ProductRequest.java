package com.shopkart.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductRequest(
    @NotBlank String name,
    String description,
    @NotNull @DecimalMin("0.01") BigDecimal price,
    BigDecimal mrp,
    String brand,
    String sizes,
    String imageUrl,
    @NotNull @Min(0) Integer stock,
    Long categoryId,
    Boolean featured
) {}
