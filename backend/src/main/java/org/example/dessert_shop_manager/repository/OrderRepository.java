package org.example.dessert_shop_manager.repository;

import org.example.dessert_shop_manager.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find orders by status
    List<Order> findByStatus(org.example.dessert_shop_manager.entity.OrderStatus status);

    // Find orders after a certain date (for today's orders)
    List<Order> findByOrderDateAfter(LocalDateTime date);

    // Find orders by customer
    List<Order> findByCustomerId(Long customerId);

    // Find pending orders (for kitchen display)
    List<Order> findByStatusOrderByOrderDateAsc(org.example.dessert_shop_manager.entity.OrderStatus status);
    
    // NEW: Fetch orders with customers eagerly loaded
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer ORDER BY o.orderDate DESC")
    List<Order> findAllWithCustomers();
    
    // NEW: Fetch today's orders with customers
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer WHERE o.orderDate > :date ORDER BY o.orderDate DESC")
    List<Order> findTodayOrdersWithCustomers(LocalDateTime date);
}
