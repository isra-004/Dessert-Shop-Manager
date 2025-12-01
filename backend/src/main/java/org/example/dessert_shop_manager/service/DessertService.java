package org.example.dessert_shop_manager.service;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.example.dessert_shop_manager.entity.Dessert;
import org.example.dessert_shop_manager.repository.DessertRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class DessertService {

    private final DessertRepository dessertRepository;


    @PostConstruct
    public void initSampleData() {
        // Only add sample data if no desserts exist
        if (dessertRepository.count() == 0) {
            List<Dessert> sampleDesserts = Arrays.asList(
                    createDessert("Chocolate Cake", "Rich and moist chocolate cake with chocolate frosting", 12.99, "CAKE", 15, 20, 350, Arrays.asList("flour", "sugar", "cocoa", "eggs", "butter"), "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=300&h=200&fit=crop"),
                    createDessert("Vanilla Ice Cream", "Creamy vanilla ice cream made with real vanilla beans", 6.99, "ICE_CREAM", 25, 5, 200, Arrays.asList("cream", "milk", "sugar", "vanilla", "egg yolks"), "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=300&h=200&fit=crop"),
                    createDessert("Chocolate Chip Cookies", "Classic cookies with melty chocolate chips", 4.99, "COOKIE", 30, 15, 150, Arrays.asList("flour", "butter", "sugar", "chocolate chips", "eggs"), "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?w=300&h=200&fit=crop"),
                    createDessert("Fruit Tart", "Buttery crust with pastry cream and fresh fruits", 8.99, "PASTRY", 12, 25, 280, Arrays.asList("flour", "butter", "eggs", "cream", "fresh fruits"), "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300&h=200&fit=crop"),
                    createDessert("Iced Coffee", "Chilled coffee with milk and sweetener", 3.99, "BEVERAGE", 50, 3, 80, Arrays.asList("coffee", "milk", "ice", "sugar"), "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=300&h=200&fit=crop")
            );

            dessertRepository.saveAll(sampleDesserts);
            System.out.println("✅ Sample desserts added to database! Total: " + sampleDesserts.size());
        } else {
            System.out.println("✅ Database already contains " + dessertRepository.count() + " desserts");
        }
    }

    private Dessert createDessert(String name, String description, double price, String category,
                                  int stockQuantity, int preparationTime, int calories,
                                  List<String> ingredients, String imageUrl) {
        Dessert dessert = new Dessert();
        dessert.setName(name);
        dessert.setDescription(description);
        dessert.setPrice(price);
        dessert.setCategory(category);
        dessert.setStockQuantity(stockQuantity);
        dessert.setPreparationTime(preparationTime);
        dessert.setCalories(calories);
        dessert.setIngredients(ingredients);
        dessert.setImageUrl(imageUrl);
        dessert.setAvailable(stockQuantity > 0);
        return dessert;
    }



    // No more NutritionApiService dependency!
    public DessertService(DessertRepository dessertRepository) {
        this.dessertRepository = dessertRepository;
    }

    @Transactional
    public Dessert saveDessert(Dessert dessert) {
        // Simple validation - no nutrition calculations
        if (dessert.getStockQuantity() != null && dessert.getStockQuantity() > 0) {
            dessert.setAvailable(true);
        }
        return dessertRepository.save(dessert);
    }

    // All other methods remain but are simpler
    public List<Dessert> getAllDesserts() {
        return dessertRepository.findAll();
    }

    public Optional<Dessert> getDessertById(Long id) {
        return dessertRepository.findById(id);
    }

    public List<Dessert> getAvailableDesserts() {
        return dessertRepository.findByAvailableTrue();
    }

    public List<Dessert> getDessertsByCategory(String category) {
        return dessertRepository.findByCategoryAndAvailableTrue(category);
    }

    public void updateStock(Long dessertId, Integer quantityChange) {
        Dessert dessert = dessertRepository.findById(dessertId)
                .orElseThrow(() -> new RuntimeException("Dessert not found"));

        int newStock = dessert.getStockQuantity() + quantityChange;
        dessert.setStockQuantity(Math.max(0, newStock));
        dessert.setAvailable(newStock > 0);

        dessertRepository.save(dessert);
    }

    public List<Dessert> getBestSellers() {
        return dessertRepository.findTop5ByOrderByStockQuantityDesc();
    }

    public List<Dessert> searchDesserts(String query) {
        return dessertRepository.findByNameContainingIgnoreCase(query);
    }

    public void deleteDessert(Long id) {
        dessertRepository.deleteById(id);
    }
}