package com.smartsagar.backend.operations;

import com.smartsagar.backend.service.SosService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.springframework.http.HttpStatus.CONFLICT;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class Incidents {
    private final JdbcClient db;
    private final SosService sos;
    enum State { ACKNOWLEDGED, ASSIGNED, RESOLVED, CANCELLED, ESCALATED }

    private boolean operator(Authentication user) {
        return user.getAuthorities().stream().anyMatch(a -> Set.of("ROLE_ADMIN","ROLE_OPERATOR").contains(a.getAuthority()));
    }

    @GetMapping("/incidents")
    public List<Map<String,Object>> list(Authentication user) {
        return db.sql("""
            select id,status,incident_type,severity,crew_count,needs_medical_aid,latitude,longitude,
                created_at,operator_id,vessel_id,version from sos_incidents
            where owner_id=? or ? order by id desc limit 100
            """).params(Long.parseLong(user.getName()),operator(user)).query().listOfRows();
    }

    @GetMapping("/incidents/{id}/events")
    public List<Map<String,Object>> history(@PathVariable long id,Authentication user) {
        return db.sql("""
            select e.state,e.occurred_at,n.delivered_at from incident_events e join sos_incidents i on i.id=e.incident_id
            left join notifications n on n.event_id=e.id where i.id=? and (i.owner_id=? or ?) order by e.id
            """).params(id,Long.parseLong(user.getName()),operator(user)).query().listOfRows();
    }

    @PutMapping("/incidents/{id}") @Transactional
    public void change(@PathVariable long id, @RequestParam State state, @RequestParam long version, Authentication user) {
        long actor=Long.parseLong(user.getName());
        String condition = switch (state) {
            case CANCELLED -> "owner_id=:actor and status in ('CREATED','NOTIFIED','ESCALATED')";
            case ACKNOWLEDGED -> "status in ('NOTIFIED','ESCALATED')";
            case ASSIGNED -> "status='ACKNOWLEDGED'";
            case RESOLVED -> "status='ASSIGNED' and operator_id=:actor";
            case ESCALATED -> "status in ('CREATED','NOTIFIED','ACKNOWLEDGED')";
        };
        if (state!=State.CANCELLED && !operator(user))
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Operator access required.");
        int changed = db.sql("""
                update sos_incidents set status=:state,version=version+1,
                operator_id=case when :state='ASSIGNED' then :actor else operator_id end
                where id=:id and version=:version and
                """ + condition).param("state",state.name()).param("actor",actor)
                .param("id",id).param("version",version).update();
        if (changed==0) throw new ResponseStatusException(CONFLICT,"Incident changed or transition unavailable.");
        sos.event(id,actor,state.name());
    }

    @Transactional @Scheduled(fixedDelay=60000)
    public void escalate() {
        db.sql("""
            update sos_incidents set status='ESCALATED',version=version+1
            where status in ('NOTIFIED','CREATED') and created_at<now()-interval '10 minutes' returning id
            """).query(Long.class).list().forEach(id -> sos.event(id,null,"ESCALATED"));
        db.sql("delete from sessions where expires_at<now()").update();
    }
}
