package com.smartsagar.backend.operations;

import com.smartsagar.backend.service.SosService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.*;

@Service
@RequiredArgsConstructor
public class Delivery {
    private final JdbcClient db;
    private final SosService sos;
    private final SimpMessagingTemplate socket;

    @Transactional
    public void accept(long event) {
        int inserted = db.sql("insert into notifications(event_id) values(?) on conflict do nothing").param(event).update();
        if (inserted==0) return;
        db.sql("""
                update sos_incidents i set status='NOTIFIED',version=version+1 from incident_events e
                where e.id=? and e.incident_id=i.id and e.state='CREATED' and i.status='CREATED' returning i.id
                """).param(event).query(Long.class).optional().ifPresent(id -> sos.event(id,null,"NOTIFIED"));
        // Only publish an invalidation. The authenticated REST query enforces data visibility.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            public void afterCommit() { socket.convertAndSend("/topic/refresh","refresh"); }
        });
    }
}
