package org.example.dessert_shop_manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "customers")
@Getter
@Setter
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String email;
    private String phone;
    private String address;

    @OneToMany(mappedBy = "customer")
    @JsonIgnore // BREAK CIRCULAR REFERENCE: Customer -> Order -> Customer
    private List<Order> orders;

    private Integer loyaltyPoints = 0;
}