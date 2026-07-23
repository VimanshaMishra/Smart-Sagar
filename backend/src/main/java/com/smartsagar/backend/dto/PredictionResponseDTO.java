package com.smartsagar.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PredictionResponseDTO {
    private Long id;
    private String speciesName;
    private int yearsToPredict;
    private double predictedPopulation;
    private String extinctionRisk;
    private String message;
}
