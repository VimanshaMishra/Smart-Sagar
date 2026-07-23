package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.ZoneResponseDTO;
import com.smartsagar.backend.model.FishingZone;
import com.smartsagar.backend.model.ZoneType;
import com.smartsagar.backend.repository.FishingZoneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FishingZoneService {

    @Autowired
    private FishingZoneRepository repository;

    // Sab zones laao
    public List<ZoneResponseDTO> getAllZones() {
        return repository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Type se filter karo (Safe/Restricted/Danger)
    public List<ZoneResponseDTO> getZonesByType(ZoneType type) {
        return repository.findByZoneType(type)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Search karo naam se
    public List<ZoneResponseDTO> searchZones(String keyword) {
        return repository.findByZoneNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Entity ko DTO mein convert karne ka helper method
    private ZoneResponseDTO convertToDTO(FishingZone zone) {
        return new ZoneResponseDTO(
                zone.getId(),
                zone.getZoneName(),
                zone.getZoneType(),
                zone.getMinLat(),
                zone.getMinLng(),
                zone.getMaxLat(),
                zone.getMaxLng(),
                zone.getRiskScore(),
                zone.getBestWindow()
        );
    }
}
