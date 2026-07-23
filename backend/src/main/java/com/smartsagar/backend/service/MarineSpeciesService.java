package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.PagedSpeciesResponseDTO;
import com.smartsagar.backend.dto.SpeciesResponseDTO;
import com.smartsagar.backend.model.MarineSpecies;
import com.smartsagar.backend.model.SpeciesType;
import com.smartsagar.backend.repository.MarineSpeciesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MarineSpeciesService {

    @Autowired
    private MarineSpeciesRepository repository;

    public PagedSpeciesResponseDTO getSpecies(int page, int size, SpeciesType type) {

        Pageable pageable = PageRequest.of(page, size);

        Page<MarineSpecies> resultPage;
        if (type != null) {
            resultPage = repository.findBySpeciesType(type, pageable);
        } else {
            resultPage = repository.findAll(pageable);
        }

        List<SpeciesResponseDTO> speciesList = resultPage.getContent()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // Summary statistics calculate karo
        List<MarineSpecies> allMatching = type != null
                ? repository.findBySpeciesType(type, Pageable.unpaged()).getContent()
                : repository.findAll();

        Set<String> uniqueNames = allMatching.stream()
                .map(MarineSpecies::getCommonName)
                .collect(Collectors.toSet());

        double avgDepth = allMatching.stream()
                .mapToDouble(MarineSpecies::getDepthMeters)
                .average()
                .orElse(0.0);

        return new PagedSpeciesResponseDTO(
                speciesList,
                resultPage.getNumber(),
                resultPage.getTotalPages(),
                resultPage.getTotalElements(),
                uniqueNames.size(),
                Math.round(avgDepth * 100.0) / 100.0
        );
    }

    private SpeciesResponseDTO convertToDTO(MarineSpecies species) {
        return new SpeciesResponseDTO(
                species.getId(),
                species.getCommonName(),
                species.getScientificName(),
                species.getSpeciesType(),
                species.getDepthMeters(),
                species.getRegion()
        );
    }
}
