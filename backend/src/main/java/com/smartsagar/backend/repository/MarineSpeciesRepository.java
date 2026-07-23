package com.smartsagar.backend.repository;

import com.smartsagar.backend.model.MarineSpecies;
import com.smartsagar.backend.model.SpeciesType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarineSpeciesRepository extends JpaRepository<MarineSpecies, Long> {

    Page<MarineSpecies> findBySpeciesType(SpeciesType speciesType, Pageable pageable);

    Page<MarineSpecies> findByDepthMetersBetween(double minDepth, double maxDepth, Pageable pageable);

    Page<MarineSpecies> findAll(Pageable pageable);
}
