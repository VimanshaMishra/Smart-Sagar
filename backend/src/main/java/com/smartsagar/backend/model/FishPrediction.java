package com.smartsagar.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "fish_predictions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FishPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String speciesName;
    private int yearsToPredict;
    private double confidenceWeight;
    private double predictedPopulation;
    private String extinctionRisk;   // "Low", "Moderate", "High", "Critical"
    private LocalDateTime createdAt;
}

