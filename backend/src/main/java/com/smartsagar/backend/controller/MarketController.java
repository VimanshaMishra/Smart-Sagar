package com.smartsagar.backend.controller;

import com.smartsagar.backend.service.MarketService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/training/market")
@RequiredArgsConstructor
public class MarketController {
    private final MarketService service;

    @GetMapping("/prices")
    public List<MarketService.Quote> getPrices() {
        return service.latest();
    }
}
