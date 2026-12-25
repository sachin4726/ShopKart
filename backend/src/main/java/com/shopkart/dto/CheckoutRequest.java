package com.shopkart.dto;

public record CheckoutRequest(
    Long addressId,
    String shippingAddress,
    String couponCode,
    String paymentMethod,
    String paymentProvider,
    String upiId,
    String cardLast4,
    String customerPhone
) {}
