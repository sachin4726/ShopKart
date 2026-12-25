package com.shopkart.dto;
import com.shopkart.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
public record StatusRequest(@NotNull OrderStatus status, String note, String location) {}
