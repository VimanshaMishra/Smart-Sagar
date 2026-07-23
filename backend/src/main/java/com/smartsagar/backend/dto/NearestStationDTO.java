package com.smartsagar.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NearestStationDTO {
    private String stationName;
    private String callSign;
    private double frequencyKhz;
    private String signalQuality;
    private double distanceKm;
}
