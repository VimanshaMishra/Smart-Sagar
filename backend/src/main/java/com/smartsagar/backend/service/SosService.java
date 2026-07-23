package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.NearestStationDTO;
import com.smartsagar.backend.dto.SosRequestDTO;
import com.smartsagar.backend.dto.SosResponseDTO;
import com.smartsagar.backend.model.ConnectionType;
import com.smartsagar.backend.model.RadioStation;
import com.smartsagar.backend.model.SosIncident;
import com.smartsagar.backend.repository.RadioStationRepository;
import com.smartsagar.backend.repository.SosIncidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class SosService {

    @Autowired
    private RadioStationRepository radioStationRepository;

    @Autowired
    private SosIncidentRepository sosIncidentRepository;

    private static final double EARTH_RADIUS_KM = 6371.0;
    private final Random random = new Random();

    public SosResponseDTO startDistressProtocol(SosRequestDTO request) throws InterruptedException {

        // Step 1: Connection type ke hisaab se transmission simulate karo
        long simulatedDelay = simulateTransmissionDelay(request.getConnectionType());

        // Step 2: Incident ko database mein save karo (delay ke baad, jaise real signal pahuncha ho)
        SosIncident incident = new SosIncident(
                null,
                request.getIncidentType(),
                request.getSeverity(),
                request.getCrewCount(),
                request.isNeedsMedicalAid(),
                request.getLatitude(),
                request.getLongitude(),
                "ACTIVE",
                request.getConnectionType(),
                simulatedDelay,
                LocalDateTime.now()
        );
        SosIncident saved = sosIncidentRepository.save(incident);

        // Step 3: Nearest radio station dhoondo
        NearestStationDTO nearest = findNearestStation(request.getLatitude(), request.getLongitude());

        // Step 4: Connection type ke hisaab se alag message do
        String transmissionMode = request.getConnectionType() == ConnectionType.SATELLITE
                ? "Satellite Uplink (Iridium-simulated)"
                : "Wi-Fi Direct";

        String message = request.getConnectionType() == ConnectionType.SATELLITE
                ? "Signal transmitted via satellite. No cellular network required. Rescue coordination initiated."
                : "Distress signal broadcasted over local network. Help is on the way.";

        return new SosResponseDTO(
                saved.getId(),
                "ACTIVE",
                nearest,
                message,
                transmissionMode,
                simulatedDelay
        );
    }

    // Real satellite signal ka delay simulate karta hai
    private long simulateTransmissionDelay(ConnectionType type) throws InterruptedException {
        long delayMs;

        if (type == ConnectionType.SATELLITE) {
            // Real satellite (jaise Iridium) mein signal ~500ms se 2000ms tak lag sakta hai
            // (Earth se satellite tak jaana, phir wapas ground station tak aana)
            delayMs = 800 + random.nextInt(1200);  // 800ms - 2000ms ke beech random
        } else {
            // WiFi/Mobile network - bahut fast
            delayMs = 50 + random.nextInt(150);    // 50ms - 200ms ke beech random
        }

        // Actual delay simulate karo (thread ko itni der rok do)
        Thread.sleep(delayMs);

        return delayMs;
    }

    public NearestStationDTO findNearestStation(double lat, double lng) {
        List<RadioStation> allStations = radioStationRepository.findAll();

        RadioStation nearestStation = null;
        double minDistance = Double.MAX_VALUE;

        for (RadioStation station : allStations) {
            double distance = calculateDistance(lat, lng, station.getLatitude(), station.getLongitude());
            if (distance < minDistance) {
                minDistance = distance;
                nearestStation = station;
            }
        }

        if (nearestStation == null) {
            throw new RuntimeException("No radio stations available");
        }

        return new NearestStationDTO(
                nearestStation.getStationName(),
                nearestStation.getCallSign(),
                nearestStation.getFrequencyKhz(),
                nearestStation.getSignalQuality(),
                Math.round(minDistance * 100.0) / 100.0
        );
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}