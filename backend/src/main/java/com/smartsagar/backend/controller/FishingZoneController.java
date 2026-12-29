package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.ZoneResponseDTO;
import com.smartsagar.backend.model.ZoneType;
import com.smartsagar.backend.service.FishingZoneService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zones")
public class FishingZoneController {

    @Autowired
    private FishingZoneService zoneService;

    @GetMapping("/training")
    public List<ZoneResponseDTO> getAllZones() {
        return zoneService.getAllZones();
    }

    @GetMapping("/type/{zoneType}")
    public List<ZoneResponseDTO> getZonesByType(@PathVariable ZoneType zoneType) {
        return zoneService.getZonesByType(zoneType);
    }

    @GetMapping("/search")
    public List<ZoneResponseDTO> searchZones(@RequestParam @NotBlank @Size(max = 100) String keyword) {
        return zoneService.searchZones(keyword.strip());
    }
}
