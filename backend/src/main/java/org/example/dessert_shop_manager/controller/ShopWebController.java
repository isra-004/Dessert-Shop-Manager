package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.entity.Dessert;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/shop")
public class ShopWebController {

    private final RestTemplate restTemplate;
    private static final String OUR_API_BASE = "http://localhost:8080/api/shop";

    public ShopWebController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping
    public String shopHome(Model model) {
        // CONSUMING OUR OWN API - Shop menu
        Dessert[] desserts = restTemplate.getForObject(OUR_API_BASE + "/menu", Dessert[].class);
        model.addAttribute("desserts", desserts != null ? Arrays.asList(desserts) : List.of());
        return "shop/menu";
    }

    @GetMapping("/category/{category}")
    public String shopByCategory(@PathVariable String category, Model model) {
        String url = OUR_API_BASE + "/menu/category/" + category;
        Dessert[] desserts = restTemplate.getForObject(url, Dessert[].class);
        model.addAttribute("desserts", Arrays.asList(desserts));
        model.addAttribute("category", category);
        return "shop/category";
    }

    @GetMapping("/bestsellers")
    public String bestSellers(Model model) {
        Dessert[] desserts = restTemplate.getForObject(OUR_API_BASE + "/bestsellers", Dessert[].class);
        model.addAttribute("desserts", Arrays.asList(desserts));
        return "shop/bestsellers";
    }
}
