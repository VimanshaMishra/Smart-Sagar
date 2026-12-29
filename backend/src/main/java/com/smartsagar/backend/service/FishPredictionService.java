package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.PredictionRequestDTO;
import com.smartsagar.backend.dto.PredictionResponseDTO;
import com.smartsagar.backend.model.FishPrediction;
import com.smartsagar.backend.repository.FishPredictionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import java.util.stream.Collectors;

@Service
public class FishPredictionService {

    @Autowired
    private FishPredictionRepository repository;

    public PredictionResponseDTO predictPopulation(PredictionRequestDTO request) {

        // Legacy scenario endpoint. An index of 100 is the baseline, never a head count.
        String speciesName = request.getSpeciesName().strip();
        double basePopulation = 100.0;

        double declineRatePerYear = (100 - request.getConfidenceWeight()) / 1000.0;

        double predictedPopulation = basePopulation *
                Math.pow(1 - declineRatePerYear, request.getYearsToPredict());

        String risk = "Unassessed";

        FishPrediction prediction = new FishPrediction(
                null,
                speciesName,
                request.getYearsToPredict(),
                request.getConfidenceWeight(),
                Math.round(predictedPopulation * 100.0) / 100.0,  // 2 decimal places tak round
                risk,
                LocalDateTime.now()
        );
        FishPrediction saved = repository.save(prediction);

        return new PredictionResponseDTO(
                saved.getId(),
                saved.getSpeciesName(),
                saved.getYearsToPredict(),
                saved.getPredictedPopulation(),
                saved.getExtinctionRisk(),
                "Scenario index (base 100), not a population estimate or extinction assessment."
        );
    }

    public List<PredictionResponseDTO> getRecentPredictions() {
        return repository.findTop10ByOrderByCreatedAtDescIdDesc()
                .stream()
                .map(p -> new PredictionResponseDTO(
                        p.getId(), p.getSpeciesName(), p.getYearsToPredict(),
                        p.getPredictedPopulation(), p.getExtinctionRisk(), null))
                .collect(Collectors.toList());
    }
}
