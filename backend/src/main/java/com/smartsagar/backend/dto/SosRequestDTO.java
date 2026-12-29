package com.smartsagar.backend.dto;

import com.smartsagar.backend.model.ConnectionType;
import com.smartsagar.backend.model.IncidentType;
import com.smartsagar.backend.model.SeverityLevel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import lombok.Data;

@Data
public class SosRequestDTO {

    @NotNull(message = "Incident type is required")
    private IncidentType incidentType;

    @NotNull(message = "Severity is required")
    private SeverityLevel severity;

    @Min(value = 1, message = "Crew count must be at least 1")
    private int crewCount;

    private boolean needsMedicalAid;

    @NotNull(message = "Latitude is required")
    @DecimalMin("-90")
    @DecimalMax("90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin("-180")
    @DecimalMax("180")
    private Double longitude;

    @NotNull(message = "Connection type is required")
    private ConnectionType connectionType;
    private Long vesselId;
}
