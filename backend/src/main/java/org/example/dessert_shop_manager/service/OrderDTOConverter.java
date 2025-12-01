package org.example.dessert_shop_manager.service;

import org.example.dessert_shop_manager.dto.OrderItemDTO;
import org.example.dessert_shop_manager.dto.OrderResponseDTO;
import org.example.dessert_shop_manager.entity.Order;
import org.example.dessert_shop_manager.entity.OrderItem;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderDTOConverter {
    
    public OrderResponseDTO convertToDTO(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        
        // IMPORTANT: Check if customer is loaded
        if (order.getCustomer() != null) {
            System.out.println("👤 Converting order " + order.getId() + 
                             " - Customer: " + order.getCustomer().getName());
            dto.setCustomerName(order.getCustomer().getName());
            dto.setCustomerEmail(order.getCustomer().getEmail());
            dto.setCustomerPhone(order.getCustomer().getPhone());
            dto.setCustomerAddress(order.getCustomer().getAddress());
        } else {
            System.out.println("⚠️ Order " + order.getId() + " has no customer!");
            dto.setCustomerName("Guest");
            dto.setCustomerEmail("guest@example.com");
        }
        
        // Use the new setter that handles LocalDateTime
        // In convertToDTO method:
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setOrderStatus(order.getStatus()); // Use the new method
        dto.setSpecialInstructions(order.getSpecialInstructions());
        
        // Convert OrderItems to DTOs
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList());
            dto.setItems(itemDTOs);
            System.out.println("📦 Order " + order.getId() + " has " + itemDTOs.size() + " items");
        } else {
            System.out.println("⚠️ Order " + order.getId() + " has no items!");
            dto.setItems(List.of());
        }
        
        return dto;
    }
    
    private OrderItemDTO convertItemToDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        if (item.getDessert() != null) {
            dto.setDessertId(item.getDessert().getId());
            dto.setDessertName(item.getDessert().getName());
            dto.setDessertImage(item.getDessert().getImageUrl());
        } else {
            dto.setDessertName("Unknown Dessert");
        }
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setItemTotal(item.getQuantity() * item.getUnitPrice());
        return dto;
    }
}