package com.smartsagar.backend.repository;

import com.smartsagar.backend.model.MarineSpecies;
import com.smartsagar.backend.model.SpeciesType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MarineSpeciesRepository extends JpaRepository<MarineSpecies, Long> {
    record Summary(long records, long names, Double averageDepth) {}

    @Query("""
            select count(s), count(distinct s.commonName), avg(s.depthMeters)
            from MarineSpecies s where :type is null or s.speciesType = :type
            """)
    Summary summarize(SpeciesType type);

    @Query("""
            select s from MarineSpecies s where :type is null or s.speciesType = :type
            order by s.id
            """)
    List<MarineSpecies> listSpecies(SpeciesType type, Pageable page);
}
