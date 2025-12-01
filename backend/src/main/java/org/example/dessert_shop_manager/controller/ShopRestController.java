package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.entity.Dessert;
import org.example.dessert_shop_manager.service.DessertService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shop")
@CrossOrigin(origins = "http://localhost:3000")
public class ShopRestController {

    private final DessertService dessertService;

    public ShopRestController(DessertService dessertService) {
        this.dessertService = dessertService;
    }

    // GET menu (available desserts)
    @GetMapping("/menu")
    public List<Dessert> getMenu() {
        return dessertService.getAvailableDesserts();
    }

    // GET menu by category
    @GetMapping("/menu/category/{category}")
    public List<Dessert> getMenuByCategory(@PathVariable String category) {
        return dessertService.getDessertsByCategory(category);
    }

    // GET bestsellers
    @GetMapping("/bestsellers")
    public List<Dessert> getBestSellers() {
        return dessertService.getBestSellers();
    }

    // SEARCH desserts
    @GetMapping("/search")
    public List<Dessert> searchDesserts(@RequestParam String query) {
        return dessertService.searchDesserts(query);
    }
}
