package org.example.dessert_shop_manager.entity;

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
    private Double price; // Simplified to Double

    private Integer stockQuantity;
    private Boolean available = true;

    private String category;
    private String imageUrl;
}
