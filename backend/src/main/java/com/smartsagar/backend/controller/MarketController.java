package com.smartsagar.backend.controller;

import com.smartsagar.backend.model.MarketPrice;
import com.smartsagar.backend.service.MarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController                    // Ye class REST API deti hai (JSON return karegi)
@RequestMapping("/api/market")     // Base URL: /api/market
public class MarketController {

    @Autowired
    private MarketService marketService;

    @GetMapping("/prices")         // Full URL: GET /api/market/prices
    public List<MarketPrice> getPrices() {
        return marketService.getTodaysMarketPrices();
    }
}