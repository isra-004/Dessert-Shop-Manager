package org.example.dessert_shop_manager.entity;

public enum OrderStatus {
    PENDING,        // Order placed but not confirmed
    CONFIRMED,      // Order confirmed by shop
    PREPARING,      // Kitchen is preparing the order
    READY,          // Order is ready for pickup/delivery
    COMPLETED,      // Order has been delivered/picked up
    CANCELLED
}
