package com.smartsagar.backend.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;

@RestController
public class CoastalFeeds {
    private static final Logger log = LoggerFactory.getLogger(CoastalFeeds.class);
    private static final String PFZ = "https://incois.gov.in/geoserver/PFZ_Automation/ows?service=WFS&version=1.1.0&request=GetFeature&typeName=PFZ_Automation:pfzlines&outputFormat=application/json";
    private static final String NFDB = "https://fmpisnfdb.in/prices/pricefilter";
    // Field names and market codes are defined by the FMPIS dashboard.
    private static final String MARKET = "draw=1&start=0&length=100&serachbystate=15&searchBymarket=123&serachbyspecies=&serachbysize=&order%5B0%5D%5Bcolumn%5D=0&columns%5B0%5D%5Bdata%5D=sno&order%5B0%5D%5Bdir%5D=asc&search%5Bvalue%5D=&serachbydate=";
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private final JsonMapper mapper;
    @Value("${RAILWAY_ENVIRONMENT_ID:}") private String environment;
    // Keep upstream I/O off the scheduler that handles incident escalations.
    @Scheduled(initialDelay=3000, fixedDelay=900000)
    void refreshFeeds() {
        if (environment.isBlank()) return;
        Thread.startVirtualThread(() -> refresh(this::zones));
        Thread.startVirtualThread(() -> refresh(this::prices));
    }

    private void refresh(Supplier<Report<?>> fetch) {
        try { fetch.get(); }
        catch (ResponseStatusException ignored) { /* logged by cached() */ }
    }

    private final Cache<String, Boolean> failed = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofSeconds(30)).maximumSize(8).build();
    private final Cache<String, Report<?>> cache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofMinutes(45)).maximumSize(8).build();

    public CoastalFeeds(JsonMapper mapper) { this.mapper = mapper; }

    public record Report<T>(String source, LocalDate date, Instant checkedAt, List<T> items) {}
    public record Zone(String id, String region, double[][][] lines) {}
    public record Price(String fishName, double minPrice, double maxPrice, Map<String,Double> sizes) {}

    @GetMapping("/api/zones")
    public Report<?> zones() {
        LocalDate today = LocalDate.now(INDIA);
        return cached("incois-"+today, () -> parseZones(request(PFZ,null,8_000_000),today));
    }

    @GetMapping("/api/market/prices")
    public Report<?> prices() {
        LocalDate today = LocalDate.now(INDIA);
        return cached("nfdb-"+today, () -> {
            Report<Price> report = parsePrices(request(NFDB,MARKET+today,250_000),today);
            if (!report.items().isEmpty()) return report;
            LocalDate yesterday = today.minusDays(1);
            return parsePrices(request(NFDB,MARKET+yesterday,250_000),yesterday);
        });
    }

    private Report<?> cached(String key, Supplier<Report<?>> fetch) {
        Report<?> existing=cache.getIfPresent(key);
        if (existing!=null && fresh(existing)) return existing;
        return cache.asMap().compute(key, (k, previous) -> {
            if (previous!=null && fresh(previous)) return previous;
            if (failed.getIfPresent(k)!=null) {
                if (usable(previous)) return previous;
                throw unavailable();
            }
            try { return fetch.get(); }
            catch (RuntimeException ex) {
                log.warn("Coastal feed {} unavailable: {}", k, ex.toString().substring(0,Math.min(180,ex.toString().length())));
                failed.put(k,true);
                if (usable(previous)) return previous;
                throw unavailable();
            }
        });
    }

    private boolean usable(Report<?> report) {
        return report!=null && report.checkedAt().isAfter(Instant.now().minusSeconds(2400));
    }

    private boolean fresh(Report<?> report) {
        return report.checkedAt().isAfter(Instant.now().minusSeconds(840));
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Provider unavailable.");
    }

    private byte[] request(String url, String form, int limit) {
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(20000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent","SmartSagar/1.0");
            try {
                if (form != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
                    try (var out = connection.getOutputStream()) { out.write(form.getBytes(StandardCharsets.UTF_8)); }
                }
                if (connection.getResponseCode()!=200) throw new IOException("HTTP "+connection.getResponseCode());
                try (var in = connection.getInputStream()) {
                    byte[] bytes = in.readNBytes(limit+1);
                    if (bytes.length>limit) throw new IOException("Oversized feed");
                    return bytes;
                }
            } finally { connection.disconnect(); }
        } catch (IOException ex) { throw new IllegalStateException(ex); }
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    record CollectionData(List<Feature> features) {}
    @JsonIgnoreProperties(ignoreUnknown=true)
    record Feature(Geometry geometry, Properties properties) {}
    record Geometry(String type, double[][][] coordinates) {}
    @JsonIgnoreProperties(ignoreUnknown=true)
    record Properties(@JsonProperty("State_Name") String state, @JsonProperty("UID") String id,
                      @JsonProperty("Year") int year, @JsonProperty("Julian_day") int day) {}

    Report<Zone> parseZones(byte[] bytes, LocalDate today) {
        var feed = mapper.readValue(bytes,CollectionData.class);
        var days = new TreeMap<LocalDate,List<Zone>>();
        for (Feature feature:feed.features()) {
            var p = feature.properties();
            var g = feature.geometry();
            if (p==null || p.state()==null || p.state().isBlank() || p.id()==null ||
                g==null || !"MultiLineString".equals(g.type()) || g.coordinates()==null) continue;
            LocalDate issued;
            try { issued=LocalDate.ofYearDay(p.year(),p.day()); }
            catch (DateTimeException invalid) { continue; }
            if (issued.isAfter(today) || issued.isBefore(today.minusDays(1))) continue;
            if (g.coordinates().length==0 || !Arrays.stream(g.coordinates()).allMatch(CoastalFeeds::validLine)) continue;
            days.computeIfAbsent(issued, ignored -> new ArrayList<>()).add(new Zone(p.id(),p.state(),g.coordinates()));
        }
        return new Report<>("INCOIS",days.isEmpty()?null:days.lastKey(),Instant.now(),
                days.isEmpty()?List.of():days.lastEntry().getValue());
    }

    private static boolean validLine(double[][] line) {
        return line!=null && line.length>=2 && Arrays.stream(line).allMatch(p ->
            p!=null && p.length>=2 && p[0]>=55 && p[0]<=100 && p[1]>=0 && p[1]<=30);
    }

    @JsonIgnoreProperties(ignoreUnknown=true)
    record Prices(List<Row> aaData) {}
    @JsonIgnoreProperties(ignoreUnknown=true)
    record Row(String sepeciesname,String small,String medium,String large,String updatedon) {}

    Report<Price> parsePrices(byte[] bytes, LocalDate day) {
        var data=mapper.readValue(bytes,Prices.class);
        String expected=day.format(DateTimeFormatter.ofPattern("dd-MM-uuuu"));
        List<Price> items=new ArrayList<>();
        for (Row row:data.aaData()) {
            if (!expected.equals(row.updatedon()) || row.sepeciesname()==null || row.sepeciesname().isBlank()) continue;
            Map<String,Double> sizes=new LinkedHashMap<>();
            addSize(sizes,"Small",row.small());
            addSize(sizes,"Medium",row.medium());
            addSize(sizes,"Large",row.large());
            if (!sizes.isEmpty()) items.add(new Price(row.sepeciesname().strip(),
                    Collections.min(sizes.values()),Collections.max(sizes.values()),sizes));
        }
        return new Report<>("NFDB FMPIS · Sassoon Dock retail market, Mumbai",items.isEmpty()?null:day,Instant.now(),items);
    }

    private static void addSize(Map<String,Double> sizes,String name,String raw) {
        if (raw==null || !raw.matches("[0-9]{1,7}(\\.[0-9]{1,2})?")) return;
        double value=Double.parseDouble(raw);
        if (value>0) sizes.put(name,value);
    }
}
