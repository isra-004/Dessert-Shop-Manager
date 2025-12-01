package org.example.dessert_shop_manager.repository;

import org.example.dessert_shop_manager.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Find order items by order ID
    List<OrderItem> findByOrderId(Long orderId);

    // Find best-selling desserts (for analytics)
    List<OrderItem> findTop10ByOrderByQuantityDesc();
}
