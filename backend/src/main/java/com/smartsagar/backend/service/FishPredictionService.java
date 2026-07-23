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

        // Step 1: Species name se ek "seed" number banao (taaki same species = consistent result)
        int speciesSeed = Math.abs(request.getSpeciesName().toLowerCase().hashCode() % 1000);

        // Step 2: Simplified formula - starting population
        double basePopulation = 50000 + (speciesSeed * 10);

        // Step 3: Har saal population ghatne ki dar (decline rate) - confidence ke basis pe
        double declineRatePerYear = (100 - request.getConfidenceWeight()) / 1000.0;

        // Step 4: Compound decline formula (jaise compound interest, lekin ulta)
        double predictedPopulation = basePopulation *
                Math.pow(1 - declineRatePerYear, request.getYearsToPredict());

        // Step 5: Extinction risk categorize karo percentage decline ke basis pe
        double percentDecline = ((basePopulation - predictedPopulation) / basePopulation) * 100;
        String risk = calculateExtinctionRisk(percentDecline);

        // Step 6: Database mein save karo (history ke liye)
        FishPrediction prediction = new FishPrediction(
                null,
                request.getSpeciesName(),
                request.getYearsToPredict(),
                request.getConfidenceWeight(),
                Math.round(predictedPopulation * 100.0) / 100.0,  // 2 decimal places tak round
                risk,
                LocalDateTime.now()
        );
        FishPrediction saved = repository.save(prediction);

        // Step 7: Response banao
        return new PredictionResponseDTO(
                saved.getId(),
                saved.getSpeciesName(),
                saved.getYearsToPredict(),
                saved.getPredictedPopulation(),
                saved.getExtinctionRisk(),
                "Prediction generated successfully"
        );
    }

    private String calculateExtinctionRisk(double percentDecline) {
        if (percentDecline < 20) return "Low";
        if (percentDecline < 40) return "Moderate";
        if (percentDecline < 60) return "High";
        return "Critical";
    }

    public List<PredictionResponseDTO> getRecentPredictions() {
        return repository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(p -> new PredictionResponseDTO(
                        p.getId(), p.getSpeciesName(), p.getYearsToPredict(),
                        p.getPredictedPopulation(), p.getExtinctionRisk(), null))
                .collect(Collectors.toList());
    }
}
