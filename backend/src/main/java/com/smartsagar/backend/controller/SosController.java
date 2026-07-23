package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.NearestStationDTO;
import com.smartsagar.backend.dto.SosRequestDTO;
import com.smartsagar.backend.dto.SosResponseDTO;
import com.smartsagar.backend.model.RadioStation;
import com.smartsagar.backend.repository.RadioStationRepository;
import com.smartsagar.backend.service.SosService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sos")
public class SosController {

    @Autowired
    private SosService sosService;

    @Autowired
    private RadioStationRepository radioStationRepository;

    @PostMapping("/start")
    public SosResponseDTO startDistress(@Valid @RequestBody SosRequestDTO request) throws InterruptedException {
        return sosService.startDistressProtocol(request);
    }

    @GetMapping("/nearest-station")
    public NearestStationDTO getNearestStation(
            @RequestParam double lat,
            @RequestParam double lng) {
        return sosService.findNearestStation(lat, lng);
    }

    @GetMapping("/stations")
    public List<RadioStation> getAllStations() {
        return radioStationRepository.findAll();
    }
}
