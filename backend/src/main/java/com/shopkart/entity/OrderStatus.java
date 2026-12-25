package com.shopkart.entity;

public enum OrderStatus {
    PLACED("Order Placed", "Order received by ShopKart."),
    CONFIRMED("Order Confirmed", "Seller has confirmed your order."),
    PROCESSING("Processing Order", "Your items are being prepared."),
    PACKED("Packed & Ready", "Package has been sealed and handed to carrier."),
    SHIPPED("Shipped", "Your package is in transit to your city."),
    OUT_FOR_DELIVERY("Out for Delivery", "Delivery partner is on the way to your address."),
    DELIVERED("Delivered", "Package delivered successfully."),
    CANCELLED("Order Cancelled", "Order has been cancelled.");

    private final String title;
    private final String defaultDescription;

    OrderStatus(String title, String defaultDescription) {
        this.title = title;
        this.defaultDescription = defaultDescription;
    }

    public String getTitle() { return title; }
    public String getDefaultDescription() { return defaultDescription; }
}
