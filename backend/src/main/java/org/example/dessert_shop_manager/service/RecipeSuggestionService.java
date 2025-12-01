package org.example.dessert_shop_manager.service;

import org.example.dessert_shop_manager.entity.Dessert;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

@Service
public class RecipeSuggestionService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String DESSERT_LIST_URL = "https://themealdb.com/api/json/v1/1/filter.php?c=Dessert";
    private static final String RECIPE_DETAIL_URL = "https://themealdb.com/api/json/v1/1/lookup.php?i=";
    
    public RecipeSuggestionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Get ALL desserts from MealDB API and convert to Dessert entities
     */
    public List<Dessert> getDessertsFromMealDB() {
        List<Dessert> desserts = new ArrayList<>();
        
        try {
            System.out.println("🌐 Fetching ALL desserts from TheMealDB API...");
            
            String response = restTemplate.getForObject(DESSERT_LIST_URL, String.class);
            
            if (response != null && response.contains("meals")) {
                JsonNode root = objectMapper.readTree(response);
                JsonNode meals = root.path("meals");
                
                if (meals.isArray() && meals.size() > 0) {
                    int totalDesserts = meals.size();
                    System.out.println("📊 Found " + totalDesserts + " desserts in API");
                    
                    // Process ALL desserts
                    for (int i = 0; i < meals.size(); i++) {
                        JsonNode meal = meals.get(i);
                        String mealId = meal.path("idMeal").asText();
                        String mealName = meal.path("strMeal").asText();
                        String imageUrl = meal.path("strMealThumb").asText();
                        
                        System.out.println("🔄 Processing " + (i + 1) + "/" + totalDesserts + ": " + mealName);
                        
                        // Get detailed recipe info
                        Map<String, Object> details = getRecipeDetails(mealId);
                        
                        // Convert to Dessert entity
                        Dessert dessert = convertToDessert(mealName, imageUrl, details);
                        
                        if (dessert != null) {
                            desserts.add(dessert);
                            System.out.println("✅ Added: " + mealName + " → " + dessert.getCategory());
                        }
                        
                        // Optional: Add small delay to avoid overwhelming API
                        Thread.sleep(100); // 100ms delay between requests
                    }
                }
            }
            
            System.out.println("🎉 Successfully fetched ALL " + desserts.size() + " desserts from TheMealDB!");
            
            // Show category distribution
            showCategoryDistribution(desserts);
            
        } catch (Exception e) {
            System.out.println("❌ Error fetching from TheMealDB: " + e.getMessage());
            e.printStackTrace();
        }
        
        return desserts;
    }
    
    /**
     * Show category distribution
     */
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
    
    /**
     * Get recipe details for a specific meal ID
     */
    private Map<String, Object> getRecipeDetails(String mealId) {
        Map<String, Object> details = new HashMap<>();
        
        try {
            String url = RECIPE_DETAIL_URL + mealId;
            String response = restTemplate.getForObject(url, String.class);
            
            if (response != null) {
                JsonNode root = objectMapper.readTree(response);
                JsonNode meals = root.path("meals");
                
                if (meals.isArray() && meals.size() > 0) {
                    JsonNode meal = meals.get(0);
                    
                    // Extract instructions
                    String instructions = meal.path("strInstructions").asText();
                    details.put("instructions", instructions);
                    
                    // Extract ingredients
                    List<String> ingredients = new ArrayList<>();
                    for (int i = 1; i <= 20; i++) {
                        String ingredient = meal.path("strIngredient" + i).asText();
                        String measure = meal.path("strMeasure" + i).asText();
                        
                        if (ingredient != null && !ingredient.trim().isEmpty() && 
                            !ingredient.equals("null") && !ingredient.equals("")) {
                            String fullIngredient = ingredient.trim();
                            if (measure != null && !measure.trim().isEmpty() && !measure.equals("null")) {
                                fullIngredient += " (" + measure.trim() + ")";
                            }
                            ingredients.add(fullIngredient);
                        }
                    }
                    details.put("ingredients", ingredients);
                    
                    // Extract YouTube video
                    String youtube = meal.path("strYoutube").asText();
                    details.put("youtube", youtube);
                    
                    // Extract area/cuisine
                    String area = meal.path("strArea").asText();
                    details.put("area", area);
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error fetching recipe details for ID " + mealId + ": " + e.getMessage());
        }
        
        return details;
    }
    
    /**
     * Convert MealDB recipe to Dessert entity
     */
    private Dessert convertToDessert(String name, String imageUrl, Map<String, Object> details) {
        Dessert dessert = new Dessert();
        
        dessert.setName(name);
        dessert.setImageUrl(imageUrl);
        
        // Set description
        if (details.containsKey("instructions")) {
            String instructions = (String) details.get("instructions");
            if (instructions != null && instructions.length() > 100) {
                dessert.setDescription(instructions.substring(0, 100) + "...");
            } else if (instructions != null) {
                dessert.setDescription(instructions);
            } else {
                dessert.setDescription("Delicious dessert from TheMealDB");
            }
        } else {
            dessert.setDescription("A delicious dessert recipe");
        }
        
        // Set ingredients
        if (details.containsKey("ingredients")) {
            List<String> ingredients = (List<String>) details.get("ingredients");
            dessert.setIngredients(ingredients);
        } else {
            dessert.setIngredients(Arrays.asList("Ingredients not specified"));
        }
        
        // Set category based on name analysis
        String category = determineCategoryFromName(name);
        dessert.setCategory(category);
        
        // Set realistic values
        PriceStockInfo info = generateRealisticValues(category, name);
        dessert.setPrice(info.price);
        dessert.setStockQuantity(info.stock);
        dessert.setAvailable(true);
        dessert.setCalories(info.calories);
        dessert.setPreparationTime(info.prepTime);
        
        return dessert;
    }
    
    /**
     * Determine category by analyzing dessert name
     */
    private String determineCategoryFromName(String dessertName) {
        if (dessertName == null) return "DESSERT";
        
        String name = dessertName.toLowerCase();
        
        // Cake detection
        if (name.contains("cake") || name.contains("gateau") || name.contains("sponge") || 
            name.contains("cheesecake") || name.contains("cupcake") || name.contains("layer")) {
            return "CAKE";
        }
        
        // Cookie/Brownie detection
        if (name.contains("cookie") || name.contains("brownie") || name.contains("biscuit") || 
            name.contains("shortbread") || name.contains("macaron") || name.contains("wafer")) {
            return "COOKIE";
        }
        
        // Pastry/Tart/Pie detection
        if (name.contains("tart") || name.contains("pie") || name.contains("pastry") || 
            name.contains("strudel") || name.contains("baklava") || name.contains("croissant") ||
            name.contains("danish") || name.contains("puff") || name.contains("éclair") ||
            name.contains("donut") || name.contains("doughnut")) {
            return "PASTRY";
        }
        
        // Pudding/Mousse/Flan detection
        if (name.contains("pudding") || name.contains("mousse") || name.contains("flan") || 
            name.contains("custard") || name.contains("trifle") || name.contains("creme") ||
            name.contains("crème") || name.contains("pancake") || name.contains("waffle") ||
            name.contains("crepe")) {
            return "PASTRY";
        }
        
        // Ice Cream/Frozen detection
        if (name.contains("ice cream") || name.contains("ice-cream") || name.contains("gelato") || 
            name.contains("sorbet") || name.contains("frozen") || name.contains("sundae")) {
            return "ICE_CREAM";
        }
        
        // Beverage detection
        if (name.contains("coffee") || name.contains("tea") || name.contains("milkshake") ||
            name.contains("smoothie") || name.contains("juice") || name.contains("drink")) {
            return "BEVERAGE";
        }
        
        // Chocolate-based desserts
        if (name.contains("chocolate") && (name.contains("bar") || name.contains("truffle") || 
            name.contains("fondue"))) {
            return "COOKIE";
        }
        
        return "DESSERT";
    }
    
    /**
     * Generate realistic values based on dessert type
     */
    private PriceStockInfo generateRealisticValues(String category, String name) {
        PriceStockInfo info = new PriceStockInfo();
        
        Random random = new Random();
        
        switch (category) {
            case "CAKE":
                info.price = 12.99 + random.nextDouble() * 8.00; // $12.99 - $20.99
                info.stock = 8 + random.nextInt(12); // 8-20 items
                info.calories = 350 + random.nextInt(200); // 350-550 calories
                info.prepTime = 45 + random.nextInt(30); // 45-75 minutes
                break;
                
            case "COOKIE":
                info.price = 4.99 + random.nextDouble() * 4.00; // $4.99 - $8.99
                info.stock = 25 + random.nextInt(25); // 25-50 items
                info.calories = 150 + random.nextInt(100); // 150-250 calories
                info.prepTime = 20 + random.nextInt(20); // 20-40 minutes
                break;
                
            case "PASTRY":
                info.price = 6.99 + random.nextDouble() * 6.00; // $6.99 - $12.99
                info.stock = 15 + random.nextInt(15); // 15-30 items
                info.calories = 250 + random.nextInt(150); // 250-400 calories
                info.prepTime = 30 + random.nextInt(25); // 30-55 minutes
                break;
                
            case "ICE_CREAM":
                info.price = 5.99 + random.nextDouble() * 3.00; // $5.99 - $8.99
                info.stock = 35 + random.nextInt(15); // 35-50 items
                info.calories = 200 + random.nextInt(100); // 200-300 calories
                info.prepTime = 10; // Usually pre-made
                break;
                
            case "BEVERAGE":
                info.price = 3.99 + random.nextDouble() * 3.00; // $3.99 - $6.99
                info.stock = 50 + random.nextInt(30); // 50-80 items
                info.calories = 100 + random.nextInt(150); // 100-250 calories
                info.prepTime = 5 + random.nextInt(10); // 5-15 minutes
                break;
                
            default: // DESSERT
                info.price = 8.99 + random.nextDouble() * 7.00; // $8.99 - $15.99
                info.stock = 20 + random.nextInt(20); // 20-40 items
                info.calories = 300 + random.nextInt(150); // 300-450 calories
                info.prepTime = 35 + random.nextInt(25); // 35-60 minutes
                break;
        }
        
        // Premium items cost more
        String lowerName = name.toLowerCase();
        if (lowerName.contains("premium") || lowerName.contains("gourmet") || 
            lowerName.contains("luxury") || lowerName.contains("special")) {
            info.price += 3.00;
        }
        
        // Chocolate items
        if (lowerName.contains("chocolate")) {
            info.price += 1.50;
            info.calories += 50;
        }
        
        return info;
    }
    
    /**
     * Helper class for price, stock, calories, and prep time
     */
    private static class PriceStockInfo {
        double price;
        int stock;
        int calories;
        int prepTime;
    }
    
    /**
     * Get just the list of dessert names and images (for frontend display)
     */
    public Map<String, Object> getDessertListForDisplay() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String response = restTemplate.getForObject(DESSERT_LIST_URL, String.class);
            
            if (response != null) {
                JsonNode root = objectMapper.readTree(response);
                JsonNode meals = root.path("meals");
                
                if (meals.isArray() && meals.size() > 0) {
                    List<Map<String, String>> dessertList = new ArrayList<>();
                    
                    for (JsonNode meal : meals) {
                        Map<String, String> dessertInfo = new HashMap<>();
                        dessertInfo.put("id", meal.path("idMeal").asText());
                        dessertInfo.put("name", meal.path("strMeal").asText());
                        dessertInfo.put("image", meal.path("strMealThumb").asText());
                        dessertList.add(dessertInfo);
                    }
                    
                    result.put("success", true);
                    result.put("count", dessertList.size());
                    result.put("desserts", dessertList);
                    result.put("message", "Found " + dessertList.size() + " desserts in API");
                    return result;
                }
            }
        } catch (Exception e) {
            System.out.println("Error getting dessert list: " + e.getMessage());
        }
        
        result.put("success", false);
        result.put("desserts", Collections.emptyList());
        result.put("message", "Failed to fetch desserts from API");
        return result;
    }
    
    /**
     * Simple API health check
     */
    public boolean isApiWorking() {
        try {
            String response = restTemplate.getForObject(DESSERT_LIST_URL, String.class);
            return response != null && response.contains("meals");
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get recipe details by ID (public method for controller)
     */
    public Map<String, Object> getRecipeDetailsById(String mealId) {
        return getRecipeDetails(mealId);
    }
    
    /**
     * Get a random dessert recipe
     */
    public Map<String, Object> getRandomRecipe() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String randomUrl = "https://themealdb.com/api/json/v1/1/random.php";
            String response = restTemplate.getForObject(randomUrl, String.class);
            
            if (response != null) {
                JsonNode root = objectMapper.readTree(response);
                JsonNode meals = root.path("meals");
                
                if (meals.isArray() && meals.size() > 0) {
                    JsonNode meal = meals.get(0);
                    String mealId = meal.path("idMeal").asText();
                    String mealName = meal.path("strMeal").asText();
                    
                    // Check if it's a dessert
                    String category = meal.path("strCategory").asText();
                    if ("Dessert".equalsIgnoreCase(category)) {
                        Map<String, Object> details = getRecipeDetails(mealId);
                        result.put("success", true);
                        result.put("recipe", Map.of(
                            "id", mealId,
                            "name", mealName,
                            "image", meal.path("strMealThumb").asText()
                        ));
                        result.put("details", details);
                    } else {
                        // If random isn't dessert, get first dessert from list
                        Map<String, Object> allDesserts = getDessertListForDisplay();
                        if ((Boolean) allDesserts.get("success")) {
                            List<Map<String, String>> desserts = (List<Map<String, String>>) allDesserts.get("desserts");
                            if (!desserts.isEmpty()) {
                                Map<String, String> firstDessert = desserts.get(0);
                                Map<String, Object> details = getRecipeDetails(firstDessert.get("id"));
                                result.put("success", true);
                                result.put("recipe", firstDessert);
                                result.put("details", details);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error getting random recipe: " + e.getMessage());
        }
        
        if (!result.containsKey("success")) {
            result.put("success", false);
            result.put("message", "No dessert recipe found");
        }
        
        return result;
    }
}