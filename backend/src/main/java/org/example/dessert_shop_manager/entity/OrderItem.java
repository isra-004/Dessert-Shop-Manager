package org.example.dessert_shop_manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "order_items")
@Getter
@Setter
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonIgnore // BREAK CIRCULAR REFERENCE: OrderItem -> Order -> OrderItem
    private Order order;

    @ManyToOne
    @JoinColumn(name = "dessert_id")
    private Dessert dessert;

    private Integer quantity;
    private Double unitPrice;
}