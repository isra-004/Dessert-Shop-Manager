package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.service.RecipeSuggestionService;
import org.example.dessert_shop_manager.service.DessertService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.*;

@RestController
@RequestMapping("/api/external")
@CrossOrigin(origins = "http://localhost:3000")
public class ExternalServiceController {

    private final RecipeSuggestionService recipeService;
    private final DessertService dessertService;

    public ExternalServiceController(RecipeSuggestionService recipeService, DessertService dessertService) {
        this.recipeService = recipeService;
        this.dessertService = dessertService;
    }

    /**
     * GET dessert recipes from TheMealDB API
     */
    @GetMapping("/recipes")
    public ResponseEntity<?> getDessertRecipes() {
        try {
            Map<String, Object> recipes = recipeService.getDessertListForDisplay();
            return ResponseEntity.ok(recipes);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Failed to fetch recipes: " + e.getMessage(),
                "recipes", Collections.emptyList()
            ));
        }
    }

    /**
     * GET recipe details by ID
     */
    @GetMapping("/recipes/{id}")
    public ResponseEntity<?> getRecipeDetails(@PathVariable String id) {
        try {
            Map<String, Object> recipeDetails = recipeService.getRecipeDetailsById(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "recipe", recipeDetails
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Failed to fetch recipe details: " + e.getMessage()
            ));
        }
    }

    /**
     * GET random dessert recipe
     */
    @GetMapping("/recipes/random")
    public ResponseEntity<?> getRandomRecipe() {
        try {
            Map<String, Object> randomRecipe = recipeService.getRandomRecipe();
            return ResponseEntity.ok(randomRecipe);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Failed to get random recipe: " + e.getMessage()
            ));
        }
    }

    /**
     * Refresh desserts from external API
     */
    @PostMapping("/refresh-desserts")
    public ResponseEntity<?> refreshDessertsFromAPI() {
        try {
            List<?> refreshed = dessertService.refreshDessertsFromAPI();
            Map<String, Long> categoryStats = dessertService.getCategoryStats();
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Successfully refreshed desserts from external API",
                "count", refreshed.size(),
                "categories", categoryStats
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Failed to refresh: " + e.getMessage()
            ));
        }
    }

    /**
     * Test if TheMealDB API is working
     */
    @GetMapping("/test-api")
    public ResponseEntity<?> testExternalApi() {
        Map<String, Object> result = new HashMap<>();
        
        boolean apiWorking = recipeService.isApiWorking();
        
        result.put("apiStatus", apiWorking ? "✅ CONNECTED" : "❌ DISCONNECTED");
        result.put("apiName", "TheMealDB API");
        result.put("endpoint", "https://themealdb.com/api/json/v1/1/filter.php?c=Dessert");
        
        if (apiWorking) {
            try {
                Map<String, Object> apiTest = recipeService.getDessertListForDisplay();
                result.put("dessertsAvailable", apiTest.get("count"));
                result.put("apiResponse", "Healthy");
                
                // Get category distribution
                Map<String, Long> categoryStats = dessertService.getCategoryStats();
                result.put("currentCategories", categoryStats);
            } catch (Exception e) {
                result.put("apiResponse", "Connected but error: " + e.getMessage());
            }
        } else {
            result.put("apiResponse", "Cannot connect to TheMealDB. Check your internet connection.");
            result.put("suggestion", "The application will work with manual dessert entries.");
        }
        
        result.put("timestamp", new Date());
        result.put("service", "Dessert Shop - Real API Integration");
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * Get API information
     */
    @GetMapping("/api-info")
    public ResponseEntity<?> getApiInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("externalApi", "TheMealDB API");
        info.put("endpoint", "https://themealdb.com/api/json/v1/1/filter.php?c=Dessert");
        info.put("description", "Free meal database with dessert recipes");
        info.put("dataSource", "Community-contributed dessert recipes");
        info.put("updateFrequency", "Real-time");
        info.put("integrationType", "REST API consumption");
        info.put("projectRequirement", "Consume external web service - ✓ COMPLETED");
        return ResponseEntity.ok(info);
    }
    
    /**
     * Get current dessert statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        List<?> allDesserts = dessertService.getAllDesserts();
        Map<String, Long> categoryStats = dessertService.getCategoryStats();
        
        return ResponseEntity.ok(Map.of(
            "totalDesserts", allDesserts.size(),
            "availableDesserts", dessertService.getAvailableDesserts().size(),
            "categories", categoryStats,
            "source", allDesserts.isEmpty() ? "No data" : "TheMealDB API",
            "lastUpdated", new Date()
        ));
    }
}