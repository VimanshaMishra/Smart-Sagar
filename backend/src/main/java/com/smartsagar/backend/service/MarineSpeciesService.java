package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.PagedSpeciesResponseDTO;
import com.smartsagar.backend.dto.SpeciesResponseDTO;
import com.smartsagar.backend.model.MarineSpecies;
import com.smartsagar.backend.model.SpeciesType;
import com.smartsagar.backend.repository.MarineSpeciesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MarineSpeciesService {
    private final MarineSpeciesRepository repository;

    @Transactional(readOnly = true)
    public PagedSpeciesResponseDTO getSpecies(int page, int size, SpeciesType type) {
        var summary = repository.summarize(type);
        long pages = Math.ceilDiv(summary.records(), size);
        List<SpeciesResponseDTO> species = page >= pages ? List.of() :
                repository.listSpecies(type, PageRequest.of(page, size)).stream()
                        .map(this::convertToDTO).toList();

        double depth = summary.averageDepth() == null ? 0 : summary.averageDepth();
        return new PagedSpeciesResponseDTO(species, page, pages, summary.records(),
                summary.names(), Math.round(depth * 100.0) / 100.0);
    }

    private SpeciesResponseDTO convertToDTO(MarineSpecies species) {
        return new SpeciesResponseDTO(
                species.getId(), species.getCommonName(), species.getScientificName(),
                species.getSpeciesType(), species.getDepthMeters(), species.getRegion());
    }
}
