package com.smartsagar.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagedSpeciesResponseDTO {
    private List<SpeciesResponseDTO> species;
    private int currentPage;
    private long totalPages;
    private long totalRecords;
    private long uniqueSpeciesCount;
    private double avgDepth;
}