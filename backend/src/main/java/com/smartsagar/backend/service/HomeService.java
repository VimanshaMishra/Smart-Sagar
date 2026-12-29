package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.OceanIntelligenceDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HomeService {
    private final JdbcClient db;
    public OceanIntelligenceDTO getOceanIntelligence() {
        return db.sql("""
                select (select count(distinct scientific_name) from marine_species) species,
                       (select count(*) from fishing_zones) zones,
                       (select count(*) from radio_stations) stations,
                       (select coalesce(sum(sightings),0) from observations) observations
                """).query(OceanIntelligenceDTO.class).single();
    }
}
