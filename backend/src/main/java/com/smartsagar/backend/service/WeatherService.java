package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.WeatherResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WeatherService {

    @Autowired
    private RestTemplate restTemplate;

    public WeatherResponseDTO getWeatherForLocation(double lat, double lng) {

        // Step 1: Open-Meteo API ka URL banao
        String url = String.format(
                "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&current=temperature_2m,wind_speed_10m,weather_code",
                lat, lng
        );

        // Step 2: External API ko call karo, response ko Map mein le lo
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        // Step 3: Response se zaroori data nikaalo
        Map<String, Object> current = (Map<String, Object>) response.get("current");
        double temperature = ((Number) current.get("temperature_2m")).doubleValue();
        double windSpeed = ((Number) current.get("wind_speed_10m")).doubleValue();
        int weatherCode = ((Number) current.get("weather_code")).intValue();

        // Step 4: Apna khud ka business logic add karo - risk calculate karo
        String condition = mapWeatherCodeToCondition(weatherCode);
        String riskLevel = calculateRiskLevel(windSpeed);
        boolean stormAlert = windSpeed > 40;  // 40 km/h se zyada hawa = storm alert

        return new WeatherResponseDTO(lat, lng, temperature, windSpeed, condition, riskLevel, stormAlert);
    }

    // Weather code ko readable text mein convert karo
    private String mapWeatherCodeToCondition(int code) {
        if (code == 0) return "Clear Sky";
        if (code <= 3) return "Partly Cloudy";
        if (code <= 48) return "Foggy";
        if (code <= 67) return "Rainy";
        if (code <= 82) return "Showers";
        if (code >= 95) return "Thunderstorm";
        return "Unknown";
    }

    // Apna khud ka risk calculation - ye "business logic" hai
    private String calculateRiskLevel(double windSpeed) {
        if (windSpeed < 20) return "Low";
        if (windSpeed < 40) return "Moderate";
        return "High";
    }
}
