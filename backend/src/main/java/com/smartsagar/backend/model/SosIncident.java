package com.smartsagar.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "sos_incidents")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SosIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private IncidentType incidentType;

    @Enumerated(EnumType.STRING)
    private SeverityLevel severity;

    private int crewCount;
    private boolean needsMedicalAid;
    private double latitude;
    private double longitude;
    private String status;

    @Enumerated(EnumType.STRING)
    private ConnectionType connectionType;

    private long transmissionDelayMs;

    private LocalDateTime createdAt;

    @jakarta.persistence.Column(length = 36, unique = true)
    private String requestKey;
}