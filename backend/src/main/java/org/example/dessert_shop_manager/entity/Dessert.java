package org.example.dessert_shop_manager.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "desserts")
@Getter
@Setter
public class Dessert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;
    private Integer calories;
    private Integer preparationTime;

    @ElementCollection
    private List<String> ingredients;

    @Column(nullable = false)
    private Double price;

    private Integer stockQuantity;
    private Boolean available = true;
    private String category;
    private String imageUrl;
    
    // FIX: Add this if you have OrderItems referencing Dessert
    @OneToMany(mappedBy = "dessert", fetch = FetchType.LAZY)
    @JsonIgnore // Prevent circular reference
    private List<OrderItem> orderItems;
}
