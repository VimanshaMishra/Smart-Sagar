package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.NearestStationDTO;
import com.smartsagar.backend.dto.SosRequestDTO;
import com.smartsagar.backend.dto.SosResponseDTO;
import com.smartsagar.backend.model.RadioStation;
import com.smartsagar.backend.repository.RadioStationRepository;
import com.smartsagar.backend.service.SosService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sos")
public class SosController {

    @Autowired
    private SosService sosService;

    @Autowired
    private RadioStationRepository radioStationRepository;

    @PostMapping("/start")
    public SosResponseDTO startDistress(
            @Valid @RequestBody SosRequestDTO request,
            @RequestHeader(value = "Idempotency-Key", required = false) UUID requestKey, java.security.Principal user) {
        return sosService.startDistressProtocol(request, requestKey, Long.parseLong(user.getName()));
    }

    @GetMapping("/nearest-station")
    public NearestStationDTO getNearestStation(
            @RequestParam @DecimalMin("-90") @DecimalMax("90") double lat,
            @RequestParam @DecimalMin("-180") @DecimalMax("180") double lng) {
        return sosService.findNearestStation(lat, lng);
    }

    @GetMapping("/stations")
    public List<RadioStation> getAllStations() {
        return radioStationRepository.findAll();
    }
}
