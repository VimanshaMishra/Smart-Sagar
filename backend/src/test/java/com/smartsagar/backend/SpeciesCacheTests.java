package com.smartsagar.backend;

import com.smartsagar.backend.controller.MarineSpeciesController;
import com.smartsagar.backend.dto.PagedSpeciesResponseDTO;
import com.smartsagar.backend.model.SpeciesType;
import com.smartsagar.backend.service.MarineSpeciesService;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class SpeciesCacheTests {
    @Test
    void pagesAreSharedOnlyForTheSamePageSizeAndFilter() {
        var service=mock(MarineSpeciesService.class);
        var endpoint=new MarineSpeciesController(service);
        when(service.getSpecies(0,5,SpeciesType.FISH)).thenReturn(new PagedSpeciesResponseDTO());
        endpoint.getSpecies(0,5,SpeciesType.FISH);
        endpoint.getSpecies(0,5,SpeciesType.FISH);
        endpoint.getSpecies(0,5,null);
        endpoint.getSpecies(0,10,SpeciesType.FISH);
        endpoint.getSpecies(1,5,SpeciesType.FISH);
        verify(service).getSpecies(0,5,SpeciesType.FISH);
        verify(service).getSpecies(0,5,null);
        verify(service).getSpecies(0,10,SpeciesType.FISH);
        verify(service).getSpecies(1,5,SpeciesType.FISH);
    }
}
