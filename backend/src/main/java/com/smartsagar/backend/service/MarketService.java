package com.smartsagar.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarketService {
    private final JdbcClient db;
    public record Quote(long id,String fishName,double minPrice,double maxPrice,String unit,
                        String source, OffsetDateTime recordedAt) {}

    public List<Quote> latest() {
        return db.sql("""
                select distinct on (fish_name) * from market_price
                order by fish_name,recorded_at desc,id desc limit 100
                """).query(Quote.class).list();
    }
}
