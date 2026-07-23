package com.smartsagar.backend;

import com.smartsagar.backend.model.*;
import com.smartsagar.backend.repository.FishingZoneRepository;
import com.smartsagar.backend.repository.MarineSpeciesRepository;
import com.smartsagar.backend.repository.MarketPriceRepository;
import com.smartsagar.backend.repository.RadioStationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class BackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}

@Component
class DataSeeder implements CommandLineRunner {

    @Autowired
    private MarketPriceRepository marketRepository;

    @Autowired
    private FishingZoneRepository zoneRepository;

    @Autowired
    private RadioStationRepository radioStationRepository;

    @Autowired
    private MarineSpeciesRepository speciesRepository;

    @Override
    public void run(String... args) throws Exception {
        if (marketRepository.count() == 0) {
            marketRepository.save(new MarketPrice("Bombay Duck (Bombil)", 70, 110, "per kg"));
            marketRepository.save(new MarketPrice("Anchovies", 50, 80, "per kg"));
            marketRepository.save(new MarketPrice("Oil Sardine", 30, 60, "per kg"));
            marketRepository.save(new MarketPrice("Mackerel (Bangda)", 180, 220, "per kg"));
        }

        if (zoneRepository.count() == 0) {
            zoneRepository.save(new FishingZone(null, "Jamnagar Zone", ZoneType.SAFE, 22.4, 69.6, 22.6, 69.9, 15, "05:30 AM - 09:30 AM", "Gujarat"));
            zoneRepository.save(new FishingZone(null, "Veraval Restricted", ZoneType.RESTRICTED, 20.8, 70.3, 21.0, 70.5, 55, "06:00 AM - 10:00 AM", "Gujarat"));
            zoneRepository.save(new FishingZone(null, "Mumbai Danger Zone", ZoneType.DANGEROUS, 18.9, 72.7, 19.1, 72.9, 90, "N/A", "Maharashtra"));
            zoneRepository.save(new FishingZone(null, "Kolhapur Safe Zone", ZoneType.SAFE, 16.5, 74.1, 16.8, 74.4, 10, "05:00 AM - 09:00 AM", "Maharashtra"));
            zoneRepository.save(new FishingZone(null, "Chennai Restricted", ZoneType.RESTRICTED, 12.9, 80.1, 13.1, 80.3, 60, "07:00 AM - 11:00 AM", "Tamil Nadu"));
            System.out.println("Fishing zones seeded successfully!");
        }
        if (radioStationRepository.count() == 0) {
            radioStationRepository.save(new RadioStation(null, "Mumbai Radio", "VWM", 8728, 19.0760, 72.8777, "Excellent"));
            radioStationRepository.save(new RadioStation(null, "Chennai Radio", "VWC", 8294, 13.0827, 80.2707, "Excellent"));
            radioStationRepository.save(new RadioStation(null, "Kochi Radio", "VWK", 8416, 9.9312, 76.2673, "Good"));
            radioStationRepository.save(new RadioStation(null, "Vizag Radio", "VWV", 8548, 17.6868, 83.2185, "Good"));
            radioStationRepository.save(new RadioStation(null, "Goa Radio", "VWG", 8674, 15.2993, 74.1240, "Excellent"));
            radioStationRepository.save(new RadioStation(null, "Kolkata Radio", "VWX", 8362, 22.5726, 88.3639, "Good"));
            radioStationRepository.save(new RadioStation(null, "Porbandar Radio", "VWP", 8512, 21.6417, 69.6293, "Weak"));
            radioStationRepository.save(new RadioStation(null, "Tuticorin Radio", "VWT", 8482, 8.7642, 78.1348, "Good"));
            System.out.println("Radio stations seeded successfully!");
        }



        if (speciesRepository.count() == 0) {
            speciesRepository.save(new MarineSpecies(null, "Bombay Duck", "Harpadon nehereus", SpeciesType.FISH, 50, "Maharashtra", "FishBase"));
            speciesRepository.save(new MarineSpecies(null, "Indian Mackerel", "Rastrelliger kanagurta", SpeciesType.FISH, 30, "Gujarat", "OBIS"));
            speciesRepository.save(new MarineSpecies(null, "Mud Crab", "Scylla serrata", SpeciesType.CRUSTACEAN, 10, "Kerala", "OBIS"));
            speciesRepository.save(new MarineSpecies(null, "Tiger Prawn", "Penaeus monodon", SpeciesType.CRUSTACEAN, 15, "Tamil Nadu", "FishBase"));
            speciesRepository.save(new MarineSpecies(null, "Blue Mussel", "Mytilus edulis", SpeciesType.MOLLUSK, 5, "Goa", "OBIS"));
            speciesRepository.save(new MarineSpecies(null, "Indian Ocean Dolphin", "Tursiops aduncus", SpeciesType.MAMMAL, 100, "Andaman", "OBIS"));
            speciesRepository.save(new MarineSpecies(null, "Silver Pomfret", "Pampus argenteus", SpeciesType.FISH, 40, "Maharashtra", "FishBase"));
            System.out.println("Marine species seeded successfully!");
        }
    }
}