package com.shopkart.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(
    @NotBlank String label,
    @NotBlank String fullName,
    @NotBlank String phone,
    @NotBlank String street,
    @NotBlank String city,
    @NotBlank String state,
    @NotBlank String postalCode,
    String country,
    boolean defaultAddress
) {}
