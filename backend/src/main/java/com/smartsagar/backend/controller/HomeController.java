package com.smartsagar.backend.controller;

import com.smartsagar.backend.dto.OceanIntelligenceDTO;
import com.smartsagar.backend.service.HomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    @Autowired
    private HomeService homeService;

    @GetMapping("/ocean-intelligence")
    public OceanIntelligenceDTO getOceanIntelligence() {
        return homeService.getOceanIntelligence();
    }
}
