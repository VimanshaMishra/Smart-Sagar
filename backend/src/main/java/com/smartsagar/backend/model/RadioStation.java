package com.smartsagar.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "radio_stations")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RadioStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String stationName;
    private String callSign;      // "VWM"
    private double frequencyKhz;  // 8728
    private double latitude;
    private double longitude;
    private String signalQuality; // "Excellent", "Good", "Weak"
}
