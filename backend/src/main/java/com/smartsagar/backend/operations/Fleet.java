package com.smartsagar.backend.operations;

import com.smartsagar.backend.dto.NearestStationDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class Fleet {
    private final JdbcClient db;
    public record Location(@NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
                           @NotNull @DecimalMin("-180") @DecimalMax("180") Double lng) {}
    public record Vessel(@NotBlank @Size(max=100) String name, @Positive int crew) {}

    @GetMapping("/vessels")
    public List<Map<String,Object>> vessels(Principal user) {
        return db.sql("select id,name,crew from vessels where owner_id=? order by id desc limit 100")
                .param(Long.parseLong(user.getName())).query().listOfRows();
    }

    @PostMapping("/vessels")
    public long register(@Valid @RequestBody Vessel vessel, Principal user) {
        return db.sql("insert into vessels(owner_id,name,crew) values(?,?,?) on conflict do nothing returning id")
                .params(Long.parseLong(user.getName()),vessel.name().strip(),vessel.crew())
                .query(Long.class).optional().orElseThrow(() -> new ResponseStatusException(CONFLICT,"Vessel already registered."));
    }

    public void requireOwner(long id,long user) {
        if (!db.sql("select exists(select 1 from vessels where id=? and owner_id=?)")
                .params(id,user).query(Boolean.class).single())
            throw new ResponseStatusException(NOT_FOUND,"Unknown vessel.");
    }

    @PostMapping("/vessels/{id}/positions") @Transactional
    public List<String> report(@PathVariable long id, @Valid @RequestBody Location location, Principal user) {
        requireOwner(id,Long.parseLong(user.getName()));
        long position = db.sql("insert into positions(vessel_id,point) values(?,ST_Point(?,?,4326)::geography) returning id")
                .params(id,location.lng(),location.lat()).query(Long.class).single();
        return db.sql("""
                with alerts as (
                    insert into violations(position_id,zone_id)
                    select p.id,z.id from positions p join fishing_zones z on ST_Covers(z.boundary,p.point::geometry)
                    where p.id=? and z.zone_type <> 'SAFE' returning zone_id
                ) select zone_name from fishing_zones join alerts on id=zone_id
                """).param(position).query(String.class).list();
    }

    @GetMapping("/vessels/{id}/history")
    public List<Map<String,Object>> history(@PathVariable long id, Principal user) {
        requireOwner(id,Long.parseLong(user.getName()));
        return db.sql("""
                select id,recorded_at,ST_X(point::geometry) lng,ST_Y(point::geometry) lat,
                  (select count(*) from violations where position_id=p.id) alerts
                from positions p where vessel_id=? order by id desc limit 100
                """).param(id).query().listOfRows();
    }

    @GetMapping("/operator/zones/{id}/violations")
    public List<Map<String,Object>> violations(@PathVariable long id) {
        return db.sql("""
                select vessel_id,recorded_at from violations join positions on position_id=id
                where zone_id=? order by position_id desc limit 100
                """).param(id).query().listOfRows();
    }

    @GetMapping("/zones/nearby")
    public List<Map<String,Object>> nearby(@Valid @ModelAttribute Location location,
            @RequestParam(defaultValue="50") @Min(1) @Max(1000) int radiusKm) {
        return db.sql("""
                select id,zone_name,zone_type,ST_AsGeoJSON(boundary) polygon from fishing_zones
                where ST_DWithin(boundary::geography,ST_Point(?,?,4326)::geography,?) order by id limit 100
                """).params(location.lng(),location.lat(),radiusKm*1000).query().listOfRows();
    }

    @GetMapping("/stations/nearest")
    public List<NearestStationDTO> nearest(@Valid @ModelAttribute Location location,
            @RequestParam(defaultValue="5") @Min(1) @Max(50) int limit,
            @RequestParam(defaultValue="21000") @Min(1) @Max(21000) int radiusKm) {
        return db.sql("""
                select station_name,call_sign,frequency_khz,signal_quality,point <-> target distance
                from radio_stations cross join (select ST_Point(?,?,4326)::geography target) t
                where ST_DWithin(point,target,?,false) order by point <-> target limit ?
                """).params(location.lng(),location.lat(),radiusKm*1000,limit)
                .query((rs,n) -> new NearestStationDTO(rs.getString(1),rs.getString(2),
                    rs.getDouble(3),rs.getString(4),Math.round(rs.getDouble(5)/10)/100.0)).list();
    }
}
