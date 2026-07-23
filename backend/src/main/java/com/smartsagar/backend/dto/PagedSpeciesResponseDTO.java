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
    private int totalPages;
    private long totalRecords;
    private int uniqueSpeciesCount;
    private double avgDepth;
}