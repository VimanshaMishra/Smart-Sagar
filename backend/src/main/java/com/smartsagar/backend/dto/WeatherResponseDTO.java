package com.smartsagar.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeatherResponseDTO {
    private double latitude;
    private double longitude;
    private double temperature;      // Celsius
    private double windSpeed;        // km/h
    private String condition;        // "Clear", "Stormy", etc.
    private String riskLevel;        // "Low", "Moderate", "High"
    private boolean stormAlert;
    private java.time.Instant observedAt;
    private String source;
}
