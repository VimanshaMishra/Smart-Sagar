package com.smartsagar.backend.operations;
import com.smartsagar.backend.operations.Fleet.Location;

import com.smartsagar.backend.model.ZoneType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.util.*;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class Catalog {
    private final JdbcClient db;
    public record Price(@NotBlank @Size(max=100) String fishName, @PositiveOrZero long minPrice,
                        @Positive long maxPrice, @NotBlank @Size(max=50) String unit,
                        @NotBlank @Size(max=150) String source) {}
    public record Station(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=32) String callSign,
                          @Positive @Max(10000000) int frequencyKhz,@NotNull @Valid Location location) {}
    public record Zone(@NotBlank @Size(max=100) String name,@NotNull ZoneType type,@Min(0) @Max(100) int risk,
                       @NotNull @Size(min=3,max=500) List<@NotNull @Valid Location> vertices) {}

    private void audit(Principal actor,String event) {
        db.sql("insert into audit_log(actor,event) values(?,?)").params(Long.parseLong(actor.getName()),event).update();
    }

    @GetMapping("/audit")
    public List<Map<String,Object>> auditLog() {
        return db.sql("select * from audit_log order by id desc limit 100").query().listOfRows();
    }

    @PostMapping("/prices") @Transactional
    public long price(@Valid @RequestBody Price price,Principal actor) {
        if (price.minPrice()>price.maxPrice()) throw new ResponseStatusException(BAD_REQUEST,"Invalid price range.");
        long id=db.sql("insert into market_price(fish_name,min_price,max_price,unit,source) values(?,?,?,?,?) returning id")
                .params(price.fishName(),price.minPrice(),price.maxPrice(),price.unit(),price.source()).query(Long.class).single();
        audit(actor,"PRICE "+id);
        return id;
    }

    @PostMapping("/stations") @Transactional
    public long station(@Valid @RequestBody Station s,Principal actor) {
        long id=db.sql("""
                insert into radio_stations(station_name,call_sign,frequency_khz,latitude,longitude,signal_quality)
                values(?,?,?,?,?,'Unknown') returning id
                """).params(s.name(),s.callSign(),s.frequencyKhz(),s.location().lat(),s.location().lng()).query(Long.class).single();
        audit(actor,"STATION "+id);
        return id;
    }

    @PostMapping("/zones") @Transactional
    public long zone(@Valid @RequestBody Zone z,Principal actor) {
        var vertices=new ArrayList<>(z.vertices());
        if (!vertices.getFirst().equals(vertices.getLast())) vertices.add(vertices.getFirst());
        if (vertices.size()<4) throw new ResponseStatusException(BAD_REQUEST,"Polygon requires three vertices.");
        var coords = new StringJoiner(",","POLYGON((","))");
        vertices.forEach(v -> coords.add(v.lng()+" "+v.lat()));
        long id=db.sql("""
                with shape as (select ST_GeomFromText(?,4326) g)
                insert into fishing_zones(zone_name,zone_type,risk_score,boundary,min_lng,max_lng,min_lat,max_lat)
                select ?,?,?,g,ST_XMin(g),ST_XMax(g),ST_YMin(g),ST_YMax(g) from shape
                where ST_IsValid(g) and ST_Area(g)>0 returning id
                """).params(coords.toString(),z.name(),z.type().name(),z.risk()).query(Long.class).optional()
                .orElseThrow(()->new ResponseStatusException(BAD_REQUEST,"Invalid polygon."));
        audit(actor,"ZONE "+id);
        return id;
    }
}
