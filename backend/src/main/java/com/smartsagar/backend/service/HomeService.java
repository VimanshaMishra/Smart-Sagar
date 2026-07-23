package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.OceanIntelligenceDTO;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class HomeService {

    private final Random random = new Random();

    public OceanIntelligenceDTO getOceanIntelligence() {
        // Simplified simulation - real app mein ye weather + zones + historical data se calculate hota
        int catchScore = 60 + random.nextInt(35);       // 60-95 ke beech
        int highValueIndex = 55 + random.nextInt(40);    // 55-95 ke beech

        String fuelRisk = catchScore > 80 ? "Low" : catchScore > 60 ? "Moderate" : "High";
        String confidence = catchScore > 75 ? "High" : "Moderate";

        return new OceanIntelligenceDTO(
                catchScore,
                highValueIndex,
                fuelRisk,
                "05:10 AM",
                confidence
        );
    }
}
