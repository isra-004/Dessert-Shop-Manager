package org.example.dessert_shop_manager.service;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.example.dessert_shop_manager.entity.Dessert;
import org.example.dessert_shop_manager.repository.DessertRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DessertService {

    private final DessertRepository dessertRepository;
    private final RecipeSuggestionService recipeService;

    public DessertService(DessertRepository dessertRepository, RecipeSuggestionService recipeService) {
        this.dessertRepository = dessertRepository;
        this.recipeService = recipeService;
    }

    @PostConstruct
    @Transactional
    public void initSampleData() {
        // Only fetch from API if no desserts exist
        if (dessertRepository.count() == 0) {
            System.out.println("🎂 Initializing dessert database from TheMealDB API...");
            
            // Get desserts from MealDB API via RecipeSuggestionService
            List<Dessert> apiDesserts = recipeService.getDessertsFromMealDB();
            
            if (!apiDesserts.isEmpty()) {
                // Save all desserts to database
                dessertRepository.saveAll(apiDesserts);
                System.out.println("✅ Successfully loaded " + apiDesserts.size() + " real desserts from TheMealDB!");
                
                // Show categories distribution
                showCategoryDistribution(apiDesserts);
            } else {
                System.out.println("⚠️ No desserts found from API. Database will remain empty until API is available.");
                System.out.println("💡 You can add desserts manually via the admin panel.");
            }
        } else {
            System.out.println("📊 Database already contains " + dessertRepository.count() + " desserts");
            showCategoryDistribution(dessertRepository.findAll());
        }
    }
    
    private void showCategoryDistribution(List<Dessert> desserts) {
        Map<String, Integer> categoryCount = new HashMap<>();
        for (Dessert d : desserts) {
            String category = d.getCategory();
            categoryCount.put(category, categoryCount.getOrDefault(category, 0) + 1);
        }
        
        System.out.println("📈 Category Distribution:");
        for (Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " items");
        }
    }

    // Refresh desserts from external API
    @Transactional
    public List<Dessert> refreshDessertsFromAPI() {
        System.out.println("🔄 Refreshing desserts from TheMealDB API...");
        
        try {
            // Clear existing desserts
            dessertRepository.deleteAll();
            System.out.println("🗑️ Cleared existing desserts");
            
            // Get fresh data from API
            List<Dessert> apiDesserts = recipeService.getDessertsFromMealDB();
            
            if (!apiDesserts.isEmpty()) {
                List<Dessert> saved = dessertRepository.saveAll(apiDesserts);
                System.out.println("✅ Refreshed " + saved.size() + " desserts");
                showCategoryDistribution(saved);
                return saved;
            } else {
                System.out.println("⚠️ API returned no desserts");
                return List.of();
            }
        } catch (Exception e) {
            System.err.println("❌ Error refreshing from API: " + e.getMessage());
            return List.of();
        }
    }

    // All other existing methods remain the same...
    @Transactional
    public Dessert saveDessert(Dessert dessert) {
        if (dessert.getStockQuantity() != null && dessert.getStockQuantity() > 0) {
            dessert.setAvailable(true);
        }
        return dessertRepository.save(dessert);
    }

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
    
    /**
     * Get dessert categories and counts
     */
    public Map<String, Long> getCategoryStats() {
        List<Dessert> allDesserts = getAllDesserts();
        Map<String, Long> stats = new HashMap<>();
        
        for (Dessert d : allDesserts) {
            String category = d.getCategory();
            stats.put(category, stats.getOrDefault(category, 0L) + 1);
        }
        
        return stats;
    }
}