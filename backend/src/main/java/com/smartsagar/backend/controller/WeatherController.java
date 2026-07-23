package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.WeatherResponseDTO;
import com.smartsagar.backend.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping
    public WeatherResponseDTO getWeather(
            @RequestParam double lat,
            @RequestParam double lng) {
        return weatherService.getWeatherForLocation(lat, lng);
    }
}
