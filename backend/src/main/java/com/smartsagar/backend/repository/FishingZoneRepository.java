package com.smartsagar.backend.repository;

import com.smartsagar.backend.model.FishingZone;
import com.smartsagar.backend.model.ZoneType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FishingZoneRepository extends JpaRepository<FishingZone, Long> {

    // Method naam se hi Spring Data JPA query bana leta hai
    List<FishingZone> findByZoneType(ZoneType zoneType);

    List<FishingZone> findByRegionIgnoreCase(String region);

    List<FishingZone> findByZoneNameContainingIgnoreCase(String keyword);
}
