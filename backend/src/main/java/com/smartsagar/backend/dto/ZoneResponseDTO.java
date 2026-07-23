package com.smartsagar.backend.dto;

import com.smartsagar.backend.model.ZoneType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ZoneResponseDTO {
    private Long id;
    private String zoneName;
    private ZoneType zoneType;
    private double minLat;
    private double minLng;
    private double maxLat;
    private double maxLng;
    private int riskScore;
    private String bestWindow;
}
