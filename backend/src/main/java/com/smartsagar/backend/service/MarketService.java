package com.smartsagar.backend.service;

import com.smartsagar.backend.model.MarketPrice;
import com.smartsagar.backend.repository.MarketPriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarketService {

    @Autowired
    private MarketPriceRepository marketPriceRepository;

    public List<MarketPrice> getTodaysMarketPrices() {
        return marketPriceRepository.findAll();  // Database se sab records laao
    }
}