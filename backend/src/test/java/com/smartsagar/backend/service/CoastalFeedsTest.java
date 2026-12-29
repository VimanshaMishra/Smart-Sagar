package com.smartsagar.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import tools.jackson.databind.json.JsonMapper;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class CoastalFeedsTest {
    private final CoastalFeeds feeds = new CoastalFeeds(JsonMapper.builder().build());
    private final LocalDate day = LocalDate.of(2026,12,29);

    @Test void priceSizesAndDates() {
        byte[] input = """
            {"aaData":[{"sepeciesname":"Mackerel","small":"120","medium":"NA","large":"150.5","updatedon":"29-12-2026"},
                       {"sepeciesname":"Other","small":"0","large":"-30","updatedon":"29-12-2026"}]}
            """.getBytes();
        var result=feeds.parsePrices(input,day);
        assertEquals(1,result.items().size());
        var price=result.items().getFirst();
        assertEquals(120,price.minPrice());
        assertEquals(150.5,price.maxPrice());
        assertEquals(2,price.sizes().size());
        assertTrue(feeds.parsePrices(input,day.plusDays(1)).items().isEmpty());
    }

    @Test void recentGeoJsonOnly() {
        String response = """
            {"features":[{"geometry":{"type":"MultiLineString","coordinates":[[[72,19],[72.1,19.1]]]},
            "properties":{"State_Name":"MAHARASHTRA","UID":"1","Year":2026,"Julian_day":"363"}}]}
            """;
        assertEquals(day,feeds.parseZones(response.getBytes(),day.plusDays(1)).date());
        assertTrue(feeds.parseZones(response.getBytes(),day.plusDays(2)).items().isEmpty());
        assertTrue(feeds.parseZones(response.getBytes(),day.minusDays(1)).items().isEmpty());
        assertTrue(feeds.parseZones(response.replace("72.1","187").getBytes(),day).items().isEmpty());
    }

    @Test @EnabledIfEnvironmentVariable(named="CHECK_COASTAL_FEEDS",matches="yes")
    void checkProviders() {
        for (var report:java.util.List.of(feeds.zones(),feeds.prices())) {
            System.out.println(report.source()+" "+report.date()+" rows="+report.items().size());
        }
    }
}
