package com.smartsagar.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity                              // Ye batata hai "ye class ek database table hai"
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MarketPrice {

    @Id                               // Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
    private Long id;

    private String fishName;
    private double minPrice;
    private double maxPrice;
    private String unit;

    // Constructor bina id ke (naya record banate waqt use karenge)
    public MarketPrice(String fishName, double minPrice, double maxPrice, String unit) {
        this.fishName = fishName;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.unit = unit;
    }
}