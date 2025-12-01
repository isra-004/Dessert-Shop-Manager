package org.example.dessert_shop_manager.service;

import jakarta.transaction.Transactional;
import org.example.dessert_shop_manager.entity.*;
import org.example.dessert_shop_manager.repository.CustomerRepository;
import org.example.dessert_shop_manager.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final DessertService dessertService;
    private final CustomerRepository customerRepository;
    private final WeatherService weatherService;

    public OrderService(OrderRepository orderRepository,
                        DessertService dessertService,
                        CustomerRepository customerRepository,
                        WeatherService weatherService) {
        this.orderRepository = orderRepository;
        this.dessertService = dessertService;
        this.customerRepository = customerRepository;
        this.weatherService = weatherService;
    }

    @Transactional
    public Order createOrder(Customer customerData, List<OrderItem> items, String specialInstructions) {
        try {
            System.out.println("Creating order for customer: " + customerData.getName());

            // Save or find customer
            Customer customer = customerRepository.findByEmail(customerData.getEmail())
                    .orElseGet(() -> {
                        // Create new customer
                        Customer newCustomer = new Customer();
                        newCustomer.setName(customerData.getName());
                        newCustomer.setEmail(customerData.getEmail());
                        newCustomer.setPhone(customerData.getPhone());
                        newCustomer.setAddress(customerData.getAddress());
                        return customerRepository.save(newCustomer);
                    });

            // Create order
            Order order = new Order();
            order.setCustomer(customer);
            order.setOrderDate(LocalDateTime.now());
            order.setStatus(OrderStatus.PENDING);
            order.setSpecialInstructions(specialInstructions);

            // Calculate total and set order items
            double total = 0.0;
            for (OrderItem item : items) {
                // Get dessert from database to ensure it exists
                Dessert dessert = dessertService.getDessertById(item.getDessert().getId())
                        .orElseThrow(() -> new RuntimeException("Dessert not found: " + item.getDessert().getId()));

                item.setOrder(order);
                item.setDessert(dessert);
                item.setUnitPrice(dessert.getPrice());

                total += item.getUnitPrice() * item.getQuantity();

                // Update stock
                dessertService.updateStock(dessert.getId(), -item.getQuantity());
            }

            order.setTotalAmount(total);
            order.setItems(items);

            // CONSUME EXTERNAL SERVICE: Get weather for special offer
            String weatherMessage = weatherService.getWeatherForSpecialOffer();
            if (weatherMessage != null) {
                System.out.println("Weather-based offer: " + weatherMessage);
            }

            Order savedOrder = orderRepository.save(order);
            System.out.println("Order created successfully: " + savedOrder.getId());

            return savedOrder;

        } catch (Exception e) {
            System.err.println("Error creating order: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public List<Order> getTodayOrders() {
        return orderRepository.findByOrderDateAfter(LocalDateTime.now().minusDays(1));
    }

    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        orderRepository.save(order);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
}