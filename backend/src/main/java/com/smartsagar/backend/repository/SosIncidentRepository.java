package com.smartsagar.backend.repository;

import com.smartsagar.backend.model.SosIncident;
import org.springframework.data.jpa.repository.JpaRepository;


public interface SosIncidentRepository extends JpaRepository<SosIncident, Long> {
}
