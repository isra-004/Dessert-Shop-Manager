package org.example.dessert_shop_manager.service;

import org.example.dessert_shop_manager.dto.PaymentRequest;
import org.example.dessert_shop_manager.dto.PaymentResult;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {

    private final RestTemplate restTemplate;

    // Using a mock payment API for demonstration
    private static final String PAYMENT_API_URL = "https://api.paymnt.mock/payment";

    public PaymentService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public PaymentResult processPayment(PaymentRequest paymentRequest) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("amount", paymentRequest.getAmount());
        requestBody.put("currency", "USD");
        requestBody.put("paymentMethod", paymentRequest.getPaymentMethod());
        requestBody.put("orderId", paymentRequest.getOrderId());

        try {
            // Simulate API call to external payment service
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    PAYMENT_API_URL, requestBody, Map.class);

            PaymentResult result = new PaymentResult();
            result.setSuccess(true);
            result.setTransactionId("TXN_" + System.currentTimeMillis());
            result.setMessage("Payment processed successfully");

            return result;

        } catch (Exception e) {
            // Fallback: simulate successful payment for demo
            PaymentResult result = new PaymentResult();
            result.setSuccess(true);
            result.setTransactionId("TXN_DEMO_" + System.currentTimeMillis());
            result.setMessage("Demo payment - always successful");
            return result;
        }
    }
}
