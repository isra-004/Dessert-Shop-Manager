package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.dto.OrderRequest;
import org.example.dessert_shop_manager.entity.Order;
import org.example.dessert_shop_manager.entity.OrderStatus;
import org.example.dessert_shop_manager.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class OrderRestController {

    private final OrderService orderService;

    public OrderRestController(OrderService orderService) {
        this.orderService = orderService;
    }

    // GET all orders
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getTodayOrders();
    }

    // GET today's orders
    @GetMapping("/today")
    public List<Order> getTodayOrders() {
        return orderService.getTodayOrders();
    }

    // GET orders by status
    @GetMapping("/status/{status}")
    public List<Order> getOrdersByStatus(@PathVariable OrderStatus status) {
        return orderService.getOrdersByStatus(status);
    }

    // POST create new order - SIMPLIFIED VERSION
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest orderRequest) {
        try {
            System.out.println("Received order request for customer: " + orderRequest.getCustomer().getName());

            Order order = orderService.createOrder(
                    orderRequest.getCustomer(),
                    orderRequest.getItems(),
                    orderRequest.getSpecialInstructions()
            );

            // Return a simplified response to avoid serialization issues
            return ResponseEntity.ok(Map.of(
                    "id", order.getId(),
                    "status", "SUCCESS",
                    "message", "Order created successfully",
                    "orderNumber", order.getId(),
                    "totalAmount", order.getTotalAmount()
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
