package com.smartsagar.backend.dto;

import com.smartsagar.backend.model.SpeciesType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpeciesResponseDTO {
    private Long id;
    private String commonName;
    private String scientificName;
    private SpeciesType speciesType;
    private double depthMeters;
    private String region;
}