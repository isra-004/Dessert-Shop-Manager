package org.example.dessert_shop_manager.repository;

import org.example.dessert_shop_manager.entity.Dessert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DessertRepository extends JpaRepository<Dessert, Long> {

    // Find available desserts
    List<Dessert> findByAvailableTrue();

    // Find by category and availability
    List<Dessert> findByCategoryAndAvailableTrue(String category);

    // Search desserts by name
    List<Dessert> findByNameContainingIgnoreCase(String name);

    // Find top bestsellers (by stock quantity or you can add a sales field later)
    List<Dessert> findTop5ByOrderByStockQuantityDesc();

    // Find low calorie desserts
    List<Dessert> findByCaloriesLessThanEqual(Integer maxCalories);

}