package com.smartsagar.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SosResponseDTO {
    private Long incidentId;
    private String status;
    private NearestStationDTO nearestStation;
    private String message;
    private String transmissionMode;      // NAYA - "Wi-Fi Direct" ya "Satellite Uplink"
    private long transmissionDelayMs;      // NAYA - simulated delay
}