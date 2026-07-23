package com.smartsagar.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OceanIntelligenceDTO {
    private int catchForecastScore;
    private int highValueCatchIndex;
    private String fuelRiskScore;
    private String recommendedDeparture;
    private String operationalConfidence;
}
