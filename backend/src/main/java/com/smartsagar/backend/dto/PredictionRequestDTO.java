package com.smartsagar.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PredictionRequestDTO {

    @NotBlank(message = "Species name is required")
    private String speciesName;

    @Min(value = 1, message = "Years must be at least 1")
    @Max(value = 100, message = "Years cannot exceed 100")
    private int yearsToPredict;

    @Min(value = 0, message = "Confidence must be between 0 and 100")
    @Max(value = 100, message = "Confidence must be between 0 and 100")
    private double confidenceWeight;
}