package org.example.dessert_shop_manager.repository;

import org.example.dessert_shop_manager.entity.Order;
import org.example.dessert_shop_manager.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find orders by status
    List<Order> findByStatus(OrderStatus status);

    // Find orders after a certain date (for today's orders)
    List<Order> findByOrderDateAfter(LocalDateTime date);

    // Find orders by customer
    List<Order> findByCustomerId(Long customerId);

    // Find pending orders (for kitchen display)
    List<Order> findByStatusOrderByOrderDateAsc(OrderStatus status);
}
