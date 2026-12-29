package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.PagedSpeciesResponseDTO;
import com.smartsagar.backend.model.SpeciesType;
import com.smartsagar.backend.service.MarineSpeciesService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/species")
public class MarineSpeciesController {

    @Autowired
    private MarineSpeciesService service;

    @GetMapping
    public PagedSpeciesResponseDTO getSpecies(
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) SpeciesType type) {
        return service.getSpecies(page, size, type);
    }
}
