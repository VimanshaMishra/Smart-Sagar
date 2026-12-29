package com.smartsagar.backend.service;

import com.smartsagar.backend.dto.*;
import com.smartsagar.backend.operations.Fleet;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class SosService {
    private final Fleet fleet;
    private final JdbcClient db;

    @Transactional
    public SosResponseDTO startDistressProtocol(SosRequestDTO r, UUID requestKey, long owner) {
        if (r.getVesselId()!=null) fleet.requireOwner(r.getVesselId(),owner);
        var nearest = findNearestStation(r.getLatitude(),r.getLongitude());
        String key = (requestKey == null ? UUID.randomUUID() : requestKey).toString();
        var id = db.sql("""
                insert into sos_incidents(owner_id,request_key,incident_type,severity,crew_count,
                    needs_medical_aid,latitude,longitude,connection_type,vessel_id,status,transmission_delay_ms,created_at)
                values(?,?,?,?,?,?,?,?,?,?,'CREATED',0,now()) on conflict(owner_id,request_key) do nothing returning id
                """).params(owner,key,r.getIncidentType().name(),r.getSeverity().name(),r.getCrewCount(),
                        r.isNeedsMedicalAid(),r.getLatitude(),r.getLongitude(),r.getConnectionType().name(),r.getVesselId())
                .query(Long.class).optional();
        if (id.isPresent()) event(id.get(),owner,"CREATED");
        // A competing insert may have committed while the unique index was locked.
        return db.sql("""
                select id,status from sos_incidents where owner_id=? and request_key=? and incident_type=?
                and severity=? and crew_count=? and needs_medical_aid=? and latitude=? and longitude=?
                and connection_type=? and vessel_id is not distinct from ?
                """).params(owner,key,r.getIncidentType().name(),r.getSeverity().name(),r.getCrewCount(),
                    r.isNeedsMedicalAid(),r.getLatitude(),r.getLongitude(),r.getConnectionType().name(),r.getVesselId())
                .query((rs,n) -> new SosResponseDTO(rs.getLong(1),rs.getString(2),nearest,
                    "Simulation recorded. No signal was sent and no rescue service was contacted.",
                    r.getConnectionType().name()+" (simulation)",0))
                .optional().orElseThrow(() -> new ResponseStatusException(CONFLICT,"Key already used for another incident."));
    }

    public void event(long id, Long actor, String state) {
        db.sql("""
                with e as (insert into incident_events(incident_id,actor,state) values(?,?,?) returning id)
                insert into outbox(event_id) select id from e
                """).params(id,actor,state).update();
    }

    public NearestStationDTO findNearestStation(double lat, double lng) {
        return fleet.nearest(new Fleet.Location(lat,lng),1,21000).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(SERVICE_UNAVAILABLE,"No radio stations available."));
    }
}
