package org.example.dessert_shop_manager.controller;

import org.example.dessert_shop_manager.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/external")
public class ExternalServiceController {

    private final WeatherService weatherService;

    public ExternalServiceController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/weather")
    public String getWeatherInfo() {
        // DEMONSTRATE EXTERNAL SERVICE CONSUMPTION
        return weatherService.getWeatherForSpecialOffer();
    }

    @GetMapping("/test-mock-weather")
    public String testMockWeather() {
        return weatherService.getMockWeatherData();
    }
}
