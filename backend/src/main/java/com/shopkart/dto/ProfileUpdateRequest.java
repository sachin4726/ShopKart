package com.shopkart.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record ProfileUpdateRequest(
    @NotBlank String name,
    String phone,
    String gender,
    LocalDate dateOfBirth
) {}
