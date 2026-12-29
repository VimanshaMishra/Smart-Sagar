package com.smartsagar.backend.operations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequiredArgsConstructor
public class Outbox {
    private final JdbcClient db;
    private final Delivery delivery;
    private final Optional<KafkaTemplate<Object,Object>> broker;
    @Value("${smartsagar.kafka}") boolean kafka;

    @Scheduled(fixedDelay=1000)
    public void publish() {
        // Lease one event at a time. An interrupted publisher leaves a recoverable row.
        for (int i=0;i<25;i++) {
            var row = db.sql("""
                    update outbox set next_attempt=now()+interval '30 seconds' where event_id=(
                        select event_id from outbox where published_at is null and not dead and next_attempt<=now()
                        order by event_id limit 1 for update skip locked) returning event_id
                    """).query(Long.class).optional();
            if (row.isEmpty()) return;
            long id = row.get();
            try {
                if (kafka) broker.orElseThrow().send("sagar-incidents",Long.toString(id)).get(12,TimeUnit.SECONDS);
                else delivery.accept(id);
                db.sql("update outbox set published_at=now() where event_id=?").param(id).update();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                log.warn("Delivery deferred for event {} ({})",id,e.getClass().getSimpleName());
                db.sql("""
                        update outbox set attempts=attempts+1,dead=attempts>=7,
                            next_attempt=now()+interval '2 seconds'*power(2,attempts) where event_id=?
                        """).param(id).update();
                return;
            }
        }
    }

    @GetMapping("/api/admin/dead-letters")
    public List<Long> failed() {
        return db.sql("select event_id from outbox where dead order by event_id limit 100").query(Long.class).list();
    }

    @PostMapping("/api/admin/dead-letters/{id}")
    public void retry(@PathVariable long id) {
        db.sql("update outbox set attempts=0,dead=false,next_attempt=now() where dead and event_id=?").param(id).update();
    }
}

@Component
@ConditionalOnProperty(name="smartsagar.kafka",havingValue="true")
@RequiredArgsConstructor
class NotificationWorker {
    private final Delivery delivery;
    @KafkaListener(topics="sagar-incidents")
    void consume(String event) { delivery.accept(Long.parseLong(event)); }
}
