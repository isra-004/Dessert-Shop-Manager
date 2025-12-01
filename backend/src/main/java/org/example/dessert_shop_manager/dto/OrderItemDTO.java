package org.example.dessert_shop_manager.dto;

public class OrderItemDTO {
    private Long dessertId;
    private String dessertName;
    private String dessertImage;
    private Integer quantity;
    private Double unitPrice;
    private Double itemTotal;

    // Getters and Setters
    public Long getDessertId() { return dessertId; }
    public void setDessertId(Long dessertId) { this.dessertId = dessertId; }
    
    public String getDessertName() { return dessertName; }
    public void setDessertName(String dessertName) { this.dessertName = dessertName; }
    
    public String getDessertImage() { return dessertImage; }
    public void setDessertImage(String dessertImage) { this.dessertImage = dessertImage; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public Double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }
    
    public Double getItemTotal() { return itemTotal; }
    public void setItemTotal(Double itemTotal) { this.itemTotal = itemTotal; }
}