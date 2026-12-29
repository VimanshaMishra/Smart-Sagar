package com.smartsagar.backend.operations;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class Research {
    private final JdbcClient db;
    public record Observation(@NotBlank @Size(max=100) String species,@NotBlank @Size(max=100) String region,
        @NotNull @PastOrPresent LocalDate date, @Min(0) int sightings,
        @NotBlank @Size(max=255) @Pattern(regexp="https://.*") String source) {}

    @GetMapping("/observations")
    public List<Map<String,Object>> history() {
        return db.sql("""
            select species,region,extract(year from observed_on)::int as year,sum(sightings) as records,source
            from observations group by species,region,year,source order by species,region,year limit 1000
            """).query().listOfRows();
    }

    @PostMapping("/research/observations")
    public int ingest(@Valid @RequestBody Observation row) {
        return db.sql("""
            insert into observations(species,region,observed_on,sightings,source) values(?,?,?,?,?)
            on conflict(species,region,observed_on,source) do update set sightings=excluded.sightings
            """).params(row.species(),row.region(),row.date(),row.sightings(),row.source()).update();
    }
}
