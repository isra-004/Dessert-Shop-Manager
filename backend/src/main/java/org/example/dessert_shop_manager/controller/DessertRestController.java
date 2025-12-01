package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.entity.Dessert;
import org.example.dessert_shop_manager.service.DessertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/desserts")
@CrossOrigin(origins = "http://localhost:3000")
public class DessertRestController {

    private final DessertService dessertService;

    public DessertRestController(DessertService dessertService) {
        this.dessertService = dessertService;
    }

    // GET all desserts
    @GetMapping
    public List<Dessert> getAllDesserts() {
        return dessertService.getAllDesserts();
    }

    // GET dessert by ID
    @GetMapping("/{id}")
    public ResponseEntity<Dessert> getDessertById(@PathVariable Long id) {
        Optional<Dessert> dessert = dessertService.getDessertById(id);
        return dessert.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET available desserts
    @GetMapping("/available")
    public List<Dessert> getAvailableDesserts() {
        return dessertService.getAvailableDesserts();
    }

    // GET desserts by category
    @GetMapping("/category/{category}")
    public List<Dessert> getDessertsByCategory(@PathVariable String category) {
        return dessertService.getDessertsByCategory(category);
    }

    // GET bestsellers
    @GetMapping("/bestsellers")
    public List<Dessert> getBestSellers() {
        return dessertService.getBestSellers();
    }

    // POST create new dessert
    @PostMapping
    public Dessert createDessert(@RequestBody Dessert dessert) {
        return dessertService.saveDessert(dessert);
    }

    // PUT update dessert
    @PutMapping("/{id}")
    public ResponseEntity<Dessert> updateDessert(@PathVariable Long id, @RequestBody Dessert dessertDetails) {
        Optional<Dessert> existingDessert = dessertService.getDessertById(id);
        if (existingDessert.isPresent()) {
            Dessert dessert = existingDessert.get();
            dessert.setName(dessertDetails.getName());
            dessert.setDescription(dessertDetails.getDescription());
            dessert.setIngredients(dessertDetails.getIngredients());
            dessert.setPrice(dessertDetails.getPrice());
            dessert.setStockQuantity(dessertDetails.getStockQuantity());
            dessert.setAvailable(dessertDetails.getAvailable());
            dessert.setCategory(dessertDetails.getCategory());

            return ResponseEntity.ok(dessertService.saveDessert(dessert));
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE dessert
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDessert(@PathVariable Long id) {
        dessertService.deleteDessert(id);
        return ResponseEntity.ok().build();
    }

    // SEARCH desserts
    @GetMapping("/search")
    public List<Dessert> searchDesserts(@RequestParam String query) {
        return dessertService.searchDesserts(query);
    }
}