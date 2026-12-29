package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.PagedSpeciesResponseDTO;
import com.smartsagar.backend.model.SpeciesType;
import com.smartsagar.backend.service.MarineSpeciesService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/species")
public class MarineSpeciesController {

    private final MarineSpeciesService service;
    private record PageKey(int page, int size, SpeciesType type) {}

    // The catalog has no write API. Keep the cache outside the transactional service
    // so a hit needs neither a connection nor a transaction.
    private final Cache<PageKey,PagedSpeciesResponseDTO> pages = Caffeine.newBuilder()
            .maximumSize(256).expireAfterWrite(Duration.ofMinutes(5)).build();

    @GetMapping
    public PagedSpeciesResponseDTO getSpecies(
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) SpeciesType type) {
        return pages.get(new PageKey(page, size, type), key -> service.getSpecies(key.page(), key.size(), key.type()));
    }
}
