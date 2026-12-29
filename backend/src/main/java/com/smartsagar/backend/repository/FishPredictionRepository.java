package com.smartsagar.backend.repository;

import com.smartsagar.backend.model.FishPrediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FishPredictionRepository extends JpaRepository<FishPrediction, Long> {

    List<FishPrediction> findTop10ByOrderByCreatedAtDescIdDesc();
}