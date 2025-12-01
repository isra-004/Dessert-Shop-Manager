package org.example.dessert_shop_manager.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import java.util.Map;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;

    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * CONSUME EXTERNAL WEB SERVICE: OpenWeatherMap API
     * This demonstrates consuming an external REST API
     */
    public String getWeatherForSpecialOffer() {
        try {
            String apiKey = "your-api-key"; // You'd get this from OpenWeatherMap
            String city = "Paris";
            String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKey + "&units=metric";

            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> main = (Map<String, Object>) response.getBody().get("main");
                double temp = (Double) main.get("temp");

                // Create weather-based offers
                if (temp > 30) {
                    return "Hot day! Ice creams are 10% off!";
                } else if (temp < 10) {
                    return "Cold day! Hot drinks and pastries are 15% off!";
                } else {
                    return "Perfect weather! Enjoy our seasonal specials!";
                }
            }
        } catch (Exception e) {
            System.out.println("Weather API unavailable: " + e.getMessage());
        }
        return null;
    }

    /**
     * Alternative: Use a free mock API for testing
     */
    public String getMockWeatherData() {
        try {
            String url = "https://api.open-meteo.com/v1/forecast?latitude=48.8566&longitude=2.3522&current_weather=true";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return "External weather service consumed successfully!";
            }
        } catch (Exception e) {
            System.out.println("Mock weather API error: " + e.getMessage());
        }
        return "Weather service temporarily unavailable";
    }
}