package com.smartsagar.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import lombok.Data;

@Data
public class PredictionRequestDTO {

    @NotBlank(message = "Species name is required")
    @Size(max = 100)
    private String speciesName;

    @Min(value = 1, message = "Years must be at least 1")
    @Max(value = 100, message = "Years cannot exceed 100")
    private int yearsToPredict;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("100")
    private Double confidenceWeight;
}
