package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.PredictionRequestDTO;
import com.smartsagar.backend.dto.PredictionResponseDTO;
import com.smartsagar.backend.service.FishPredictionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fish")
public class FishPredictionController {

    @Autowired
    private FishPredictionService predictionService;

    @PostMapping("/predict")
    public PredictionResponseDTO predict(@Valid @RequestBody PredictionRequestDTO request) {
        return predictionService.predictPopulation(request);
    }

    @GetMapping("/predictions")
    public List<PredictionResponseDTO> getRecentPredictions() {
        return predictionService.getRecentPredictions();
    }
}
