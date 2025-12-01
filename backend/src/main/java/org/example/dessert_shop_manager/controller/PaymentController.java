package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.dto.PaymentRequest;
import org.example.dessert_shop_manager.dto.PaymentResult;
import org.example.dessert_shop_manager.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/process")
    public PaymentResult processPayment(@RequestBody PaymentRequest paymentRequest) {
        return paymentService.processPayment(paymentRequest);
    }

    @GetMapping("/test")
    public PaymentResult testPayment() {
        // Test payment
        PaymentRequest request = new PaymentRequest();
        request.setAmount(new BigDecimal("25.99"));
        request.setPaymentMethod("CARD");
        request.setOrderId(1L);

        return paymentService.processPayment(request);
    }
}