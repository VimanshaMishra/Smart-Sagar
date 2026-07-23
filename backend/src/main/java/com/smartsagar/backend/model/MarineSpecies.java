package com.smartsagar.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "marine_species")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MarineSpecies {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String commonName;
    private String scientificName;

    @Enumerated(EnumType.STRING)
    private SpeciesType speciesType;

    private double depthMeters;
    private String region;
    private String dataSource;   // "OBIS", "FishBase"
}
