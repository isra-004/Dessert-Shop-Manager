package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.entity.Order;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final RestTemplate restTemplate;

    public AdminController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        Order[] orders = restTemplate.getForObject(
                "http://localhost:8080/api/orders/today", Order[].class);

        model.addAttribute("todayOrders", orders != null ? Arrays.asList(orders) : List.of());
        return "admin/dashboard";
    }

    @PostMapping("/orders/{orderId}/status")
    public String updateOrderStatus(@PathVariable Long orderId,
                                    @RequestParam String status) {
        String url = "http://localhost:8080/api/orders/" + orderId + "/status?status=" + status;
        restTemplate.put(url, null);
        return "redirect:/admin/dashboard";
    }
}
