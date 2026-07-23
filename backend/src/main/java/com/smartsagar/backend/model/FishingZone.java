package com.smartsagar.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fishing_zones")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FishingZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String zoneName;

    @Enumerated(EnumType.STRING)
    private ZoneType zoneType;

    private double minLat;      // Boundary ka south-west corner
    private double minLng;
    private double maxLat;      // Boundary ka north-east corner
    private double maxLng;

    private int riskScore;      // 0-100
    private String bestWindow;  // "05:30 AM - 09:30 AM"
    private String region;      // "Gujarat", "Maharashtra", etc.
}
