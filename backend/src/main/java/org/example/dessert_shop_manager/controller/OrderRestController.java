package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.dto.OrderRequest;
import org.example.dessert_shop_manager.dto.OrderResponseDTO;
import org.example.dessert_shop_manager.entity.Order;
import org.example.dessert_shop_manager.entity.OrderStatus;
import org.example.dessert_shop_manager.service.OrderDTOConverter;
import org.example.dessert_shop_manager.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class OrderRestController {

    private final OrderService orderService;
    private final OrderDTOConverter orderDTOConverter;

    // Make sure constructor has both parameters
    public OrderRestController(OrderService orderService, OrderDTOConverter orderDTOConverter) {
        this.orderService = orderService;
        this.orderDTOConverter = orderDTOConverter;
    }

    // GET today's orders
    @GetMapping("/today")
    public List<OrderResponseDTO> getTodayOrders() {
        return orderService.getTodayOrders().stream()
                .map(orderDTOConverter::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET all orders
    @GetMapping
    public List<OrderResponseDTO> getAllOrders() {
        return orderService.getAllOrders().stream()
                .map(orderDTOConverter::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET orders by status
    @GetMapping("/status/{status}")
    public List<OrderResponseDTO> getOrdersByStatus(@PathVariable OrderStatus status) {
        return orderService.getOrdersByStatus(status).stream()
                .map(orderDTOConverter::convertToDTO)
                .collect(Collectors.toList());
    }

    // POST create new order
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest orderRequest) {
        try {
            System.out.println("Received order request for customer: " + orderRequest.getCustomer().getName());

            Order order = orderService.createOrder(
                    orderRequest.getCustomer(),
                    orderRequest.getItems(),
                    orderRequest.getSpecialInstructions()
            );

            // Convert to DTO
            OrderResponseDTO orderDTO = orderDTOConverter.convertToDTO(order);
            
            return ResponseEntity.ok(Map.of(
                    "id", orderDTO.getId(),
                    "status", "SUCCESS",
                    "message", "Order created successfully",
                    "orderNumber", orderDTO.getId(),
                    "totalAmount", orderDTO.getTotalAmount(),
                    "order", orderDTO
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "ERROR",
                    "message", e.getMessage()
            ));
        }
    }

    // PUT update order status
    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok().build();
    }
}