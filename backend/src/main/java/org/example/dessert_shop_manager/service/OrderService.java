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
    
    public OrderService(OrderRepository orderRepository,
                        DessertService dessertService,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.dessertService = dessertService;
        this.customerRepository = customerRepository;
    }

    // ADD THIS METHOD - it's called by OrderRestController.getAllOrders()
    public List<Order> getTodayOrders() {
        try {
            // Use the new query that eagerly loads customers
            List<Order> orders = orderRepository.findTodayOrdersWithCustomers(
                LocalDateTime.now().minusDays(1)
            );
            System.out.println("📋 Found " + orders.size() + " orders today");
            
            // Debug: Print customer names
            for (Order order : orders) {
                System.out.println("   Order #" + order.getId() + 
                                " - Customer: " + 
                                (order.getCustomer() != null ? order.getCustomer().getName() : "null"));
            }
            
            return orders;
        } catch (Exception e) {
            System.err.println("❌ Error in getTodayOrders: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public List<Order> getAllOrders() {
        try {
            // Use the new query that eagerly loads customers
            List<Order> orders = orderRepository.findAllWithCustomers();
            System.out.println("📋 Found " + orders.size() + " orders total");
            return orders;
        } catch (Exception e) {
            System.err.println("❌ Error in getAllOrders: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Transactional
    public Order createOrder(Customer customerData, List<OrderItem> items, String specialInstructions) {
        try {
            System.out.println("🛒 Creating order for: " + customerData.getName());
            System.out.println("📧 Email: " + customerData.getEmail());
            
            // 1. Save or find customer
            Customer customer = customerRepository.findByEmail(customerData.getEmail())
                    .orElseGet(() -> {
                        System.out.println("👤 Creating NEW customer: " + customerData.getEmail());
                        Customer newCustomer = new Customer();
                        newCustomer.setName(customerData.getName());
                        newCustomer.setEmail(customerData.getEmail());
                        newCustomer.setPhone(customerData.getPhone());
                        newCustomer.setAddress(customerData.getAddress());
                        newCustomer.setLoyaltyPoints(0);
                        return customerRepository.save(newCustomer);
                    });
            
            System.out.println("✅ Customer ID: " + customer.getId() + ", Name: " + customer.getName());

            // 2. Create order
            Order order = new Order();
            order.setCustomer(customer);
            order.setOrderDate(LocalDateTime.now());
            order.setStatus(OrderStatus.PENDING);
            order.setSpecialInstructions(specialInstructions);

            // 3. Calculate total and set order items
            double total = 0.0;
            for (OrderItem item : items) {
                System.out.println("🍰 Processing item - Dessert ID: " + item.getDessert().getId());
                
                // Get dessert from database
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

            Order savedOrder = orderRepository.save(order);
            System.out.println("✅ Order created successfully! ID: " + savedOrder.getId() + 
                            ", Total: $" + savedOrder.getTotalAmount() +
                            ", Customer: " + savedOrder.getCustomer().getName());
            
            // Force load customer
            savedOrder.getCustomer().getName(); // This triggers lazy loading
            
            return savedOrder;

        } catch (Exception e) {
            System.err.println("❌ Error creating order: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create order: " + e.getMessage(), e);
        }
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