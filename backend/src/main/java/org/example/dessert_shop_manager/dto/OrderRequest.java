package org.example.dessert_shop_manager.dto;

import org.example.dessert_shop_manager.entity.Customer;
import org.example.dessert_shop_manager.entity.OrderItem;

import java.util.List;

public class OrderRequest {
    private Customer customer;
    private List<OrderItem> items;
    private String specialInstructions;
    private String paymentMethod;

    // Constructors
    public OrderRequest() {}

    public OrderRequest(Customer customer, List<OrderItem> items, String specialInstructions, String paymentMethod) {
        this.customer = customer;
        this.items = items;
        this.specialInstructions = specialInstructions;
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
