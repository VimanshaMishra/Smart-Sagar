package com.smartsagar.backend;

import com.smartsagar.backend.model.MarineSpecies;
import com.smartsagar.backend.model.RadioStation;
import com.smartsagar.backend.model.SpeciesType;
import com.smartsagar.backend.repository.FishPredictionRepository;
import com.smartsagar.backend.repository.MarineSpeciesRepository;
import com.smartsagar.backend.repository.RadioStationRepository;
import com.smartsagar.backend.repository.SosIncidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import com.smartsagar.backend.security.Accounts;
import org.springframework.jdbc.core.simple.JdbcClient;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BackendApplicationTests {
    static final GenericContainer<?> postgres = new GenericContainer<>("postgis/postgis:17-3.5")
            .withEnv("POSTGRES_PASSWORD", UUID.randomUUID().toString())
            .withExposedPorts(5432)
            .waitingFor(Wait.forListeningPort()).withStartupTimeout(java.time.Duration.ofMinutes(3));

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry properties) {
        postgres.start();
        properties.add("spring.datasource.url", () -> "jdbc:postgresql://" + postgres.getHost()
                + ":" + postgres.getMappedPort(5432) + "/postgres");
        properties.add("spring.datasource.username", () -> "postgres");
        properties.add("spring.datasource.password", () -> postgres.getEnvMap().get("POSTGRES_PASSWORD"));
    }

    @Autowired JdbcClient db;

    @Autowired Accounts accounts;
    private String bearer() {
        return "Bearer "+accounts.register(new Accounts.Credentials(UUID.randomUUID()+"@example.org","test-pass-012345")).accessToken();
    }

    private static final String SOS = """
            {"incidentType":"ENGINE_FAILURE","severity":"HIGH","crewCount":3,
             "latitude":19.0,"longitude":72.0,"needsMedicalAid":false,"connectionType":"SATELLITE"}
            """;

    @Autowired MockMvc mvc;
    @Autowired MarineSpeciesRepository species;
    @Autowired RadioStationRepository stations;
    @Autowired SosIncidentRepository incidents;
    @Autowired FishPredictionRepository predictions;

    @Test
    void readinessChecksDatabaseWithoutRevealingDetails() throws Exception {
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/weather?lat=-91&lng=0", "/api/weather?lat=NaN&lng=0",
            "/api/weather?lat=19&lng=Infinity", "/api/weather?lat=0",
            "/api/sos/nearest-station?lat=0&lng=181", "/api/species?page=-1",
            "/api/species?size=101", "/api/species?size=0", "/api/species?type=OTHER",
            "/api/zones/search?keyword=  ", "/api/zones/type/UNKNOWN"
    })
    void rejectsInvalidParameters(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void speciesStatisticsCoverTheEntireFilteredSet() throws Exception {
        species.save(new MarineSpecies(null, "A", "A", SpeciesType.FISH, 10, "Goa", "sample"));
        species.save(new MarineSpecies(null, "A", "A", SpeciesType.FISH, 15, "Goa", "sample"));
        species.save(new MarineSpecies(null, "B", "B", SpeciesType.FISH, 25, "Goa", "sample"));
        species.save(new MarineSpecies(null, "C", "C", SpeciesType.MAMMAL, 110, "Goa", "sample"));
        mvc.perform(get("/api/species?type=FISH&page=1&size=2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.uniqueSpeciesCount").value(2))
                .andExpect(jsonPath("$.avgDepth").value(16.67))
                .andExpect(jsonPath("$.species.length()").value(1))
                .andExpect(jsonPath("$.species[0].commonName").value("B"));
        mvc.perform(get("/api/species")).andExpect(jsonPath("$.totalRecords").value(4))
                .andExpect(jsonPath("$.avgDepth").value(40));
        mvc.perform(get("/api/species?type=MOLLUSK")).andExpect(jsonPath("$.species").isEmpty())
                .andExpect(jsonPath("$.avgDepth").value(0));
    }

    @Test
    void predictionsRequireConfidenceAndNormalizeNames() throws Exception {
        mvc.perform(post("/api/fish/predict").contentType(APPLICATION_JSON)
                .content("{\"speciesName\":\"Cod\",\"yearsToPredict\":5}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.confidenceWeight").exists());
        assertThat(predictions.count()).isZero();
        mvc.perform(post("/api/fish/predict").contentType(APPLICATION_JSON)
                .content("{\"speciesName\":\" Cod \",\"yearsToPredict\":5,\"confidenceWeight\":75.5}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.speciesName").value("Cod"));
        mvc.perform(get("/api/fish/predictions")).andExpect(jsonPath("$[0].speciesName").value("Cod"));
    }

    @Test
    void invalidIncidentDoesNotWrite() throws Exception {
        String token=bearer();
        for (String body : new String[]{SOS.replace("19.0", "95.0"), SOS.replace("72.0", "-190"),
                SOS.replace("\"HIGH\"", "1"), SOS.replace(":3,", ":1.5,"), "{"}) {
            mvc.perform(post("/api/sos/start").header("Authorization",token).contentType(APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        assertThat(incidents.count()).isZero();
    }

    @Test
    void noStationDoesNotLeaveAnOrphanedIncident() throws Exception {
        String token=bearer();
        mvc.perform(post("/api/sos/start").header("Authorization",token).contentType(APPLICATION_JSON).content(SOS))
                .andExpect(status().isServiceUnavailable());
        assertThat(incidents.count()).isZero();
    }

    @Test
    void retryReturnsSameSimulationAndChangedPayloadConflicts() throws Exception {
        String token=bearer();
        stations.save(new RadioStation(null, "Far", "F", 1000, 10, 60, "Good"));
        stations.saveAndFlush(new RadioStation(null, "Near", "N", 1000, 19, 72, "Good"));
        String key = UUID.randomUUID().toString();
        for (int attempt = 0; attempt < 2; attempt++) {
            mvc.perform(post("/api/sos/start").header("Authorization",token).header("Idempotency-Key", key)
                            .contentType(APPLICATION_JSON).content(SOS))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CREATED"))
                    .andExpect(jsonPath("$.nearestStation.stationName").value("Near"))
                    .andExpect(jsonPath("$.nearestStation.distanceKm").value(0));
        }
        mvc.perform(post("/api/sos/start").header("Authorization",token).header("Idempotency-Key", key).contentType(APPLICATION_JSON)
                        .content(SOS.replace("HIGH", "LOW"))).andExpect(status().isConflict());
        assertThat(incidents.count()).isOne();
    }

    @Test
    void preflightAllowsOnlyConfiguredOrigins() throws Exception {
        for (String origin : new String[]{"http://localhost:5173", "https://other.example"}) {
            mvc.perform(options("/api/sos/start").header("Origin", origin)
                    .header("Access-Control-Request-Method", "POST")
                    .header("Access-Control-Request-Headers", "content-type,idempotency-key"))
                    .andExpect(origin.startsWith("http:") ? status().isOk() : status().isForbidden());
        }
    }

    @Test
    void authRequiresActiveSessionAndPreventsRoleEscalation() throws Exception {
        var session=accounts.register(new Accounts.Credentials("sailor@example.org","test-pass-012345"));
        String header="Bearer "+session.accessToken();
        mvc.perform(get("/api/incidents")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users").header("Authorization",header)).andExpect(status().isForbidden());
        mvc.perform(get("/api/incidents").header("Authorization",header)).andExpect(status().isOk());
        var token = new Accounts.Refresh(session.refreshToken());
        var next=accounts.refresh(token);
        mvc.perform(get("/api/incidents").header("Authorization",header)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/refresh").contentType(APPLICATION_JSON)
                .content("{\"refreshToken\":\""+token.refreshToken()+"\"}")).andExpect(status().isUnauthorized());
        accounts.logout(new Accounts.Refresh(next.refreshToken()));
        mvc.perform(get("/api/incidents").header("Authorization","Bearer "+next.accessToken()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void geofenceIncludesBoundaryAndIsolatesVessels() throws Exception {
        db.sql("""
            insert into fishing_zones(zone_name,zone_type,min_lat,min_lng,max_lat,max_lng,risk_score)
            values('Test Reef','RESTRICTED',19,72,20,73,70)
            """).update();
        String token=bearer();
        String id=mvc.perform(post("/api/vessels").header("Authorization",token).contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Boat\",\"crew\":4}")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String vessel="/api/vessels/"+id;
        mvc.perform(post(vessel+"/positions").header("Authorization",token).contentType(APPLICATION_JSON)
                .content("{\"lat\":19,\"lng\":72}")).andExpect(jsonPath("$[0]").value("Test Reef"));
        mvc.perform(get(vessel+"/history").header("Authorization",bearer())).andExpect(status().isNotFound());
        mvc.perform(get(vessel+"/history").header("Authorization",token)).andExpect(jsonPath("$[0].alerts").value(1));
        mvc.perform(get("/api/zones/nearby?lat=19&lng=72")).andExpect(jsonPath("$[0].zone_name").value("Test Reef"));
    }

    @Autowired com.smartsagar.backend.operations.Delivery delivery;

    @Test
    void duplicateDeliveryAndStaleUpdatesAreSafe() throws Exception {
        stations.saveAndFlush(new RadioStation(null,"Test","T",500,19,72,"Good"));
        String token=bearer();
        mvc.perform(post("/api/sos/start").header("Authorization",token).contentType(APPLICATION_JSON).content(SOS))
                .andExpect(status().isOk());
        long id=db.sql("select id from sos_incidents").query(Long.class).single();
        long event=db.sql("select event_id from outbox").query(Long.class).single();
        delivery.accept(event);
        delivery.accept(event);
        assertThat(db.sql("select count(*) from notifications").query(Integer.class).single()).isOne();
        mvc.perform(get("/api/incidents").header("Authorization",bearer())).andExpect(jsonPath("$").isEmpty());
        mvc.perform(put("/api/incidents/"+id+"?state=ACKNOWLEDGED&version=1")
                .header("Authorization",token)).andExpect(status().isForbidden());
        mvc.perform(put("/api/incidents/"+id+"?state=CANCELLED&version=0")
                .header("Authorization",token)).andExpect(status().isConflict());
        mvc.perform(put("/api/incidents/"+id+"?state=CANCELLED&version=1")
                .header("Authorization",token)).andExpect(status().isOk());
        mvc.perform(get("/api/incidents/"+id+"/events").header("Authorization",token))
                .andExpect(jsonPath("$[2].state").value("CANCELLED"));
    }

    @Test
    void aggregateDashboardUsesObservationCounts() throws Exception {
        mvc.perform(get("/api/home/ocean-intelligence")).andExpect(status().isOk())
                .andExpect(jsonPath("$.observations").value(212));
        mvc.perform(get("/api/observations")).andExpect(jsonPath("$[0].source").exists());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.paths").exists());
    }

    @Test
    void adminCatalogWritesFeedPublicViews() throws Exception {
        var credentials=new Accounts.Credentials("manager@example.org","test-password-123");
        accounts.register(credentials);
        db.sql("update accounts set role='ADMIN' where email=?").param(credentials.email()).update();
        String token="Bearer "+accounts.login(credentials).accessToken();
        mvc.perform(post("/api/admin/prices").header("Authorization",token).contentType(APPLICATION_JSON)
                .content("""
                    {"fishName":"Cod","minPrice":22,"maxPrice":35,"unit":"kg","source":"test"}
                    """)).andExpect(status().isOk());
        mvc.perform(get("/api/training/market/prices")).andExpect(jsonPath("$[0].source").value("test"));
        mvc.perform(post("/api/admin/zones").header("Authorization",token).contentType(APPLICATION_JSON)
                .content("""
                    {"name":"Triangle","type":"RESTRICTED","risk":50,
                     "vertices":[{"lat":19,"lng":72},{"lat":20,"lng":72},{"lat":19,"lng":73}]}
                    """)).andExpect(status().isOk());
        mvc.perform(get("/api/zones/nearby?lat=19.9&lng=72.9&radiusKm=1")).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/api/admin/audit").header("Authorization",token)).andExpect(jsonPath("$[0].event").exists());
    }

    @Test
    void largeCatalogReturnsOnlyRequestedRows() throws Exception {
        db.sql("""
                insert into marine_species(common_name,scientific_name,species_type,depth_meters)
                select 'Fish ' || (n%500),'Example ' || n,'FISH',n%100 from generate_series(1,100000) n
                """).update();
        mvc.perform(get("/api/species?type=FISH&page=9999&size=10")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords").value(100000))
                .andExpect(jsonPath("$.uniqueSpeciesCount").value(500))
                .andExpect(jsonPath("$.species.length()").value(10));
    }

    @Autowired org.springframework.beans.factory.config.AutowireCapableBeanFactory factory;
    @Autowired com.smartsagar.backend.operations.Outbox outbox;
    @Autowired com.smartsagar.backend.operations.Incidents workflow;

    @Test
    void demoCatalogCanBeSeededTwiceAndQueriedByTypeOrName() throws Exception {
        var seed=factory.createBean(DataSeeder.class);
        seed.run();
        seed.run();
        mvc.perform(get("/api/zones/training")).andExpect(jsonPath("$.length()").value(5));
        mvc.perform(get("/api/zones/type/RESTRICTED")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/zones/search?keyword=  mumBAi  "))
                .andExpect(jsonPath("$[0].zoneName").value("Mumbai Danger Zone"));
        mvc.perform(get("/api/sos/stations")).andExpect(jsonPath("$.length()").value(8));
        mvc.perform(get("/api/sos/nearest-station?lat=19&lng=72")).andExpect(jsonPath("$.callSign").value("VWM"));
        mvc.perform(get("/api/training/market/prices")).andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void singleInstancePublisherAndTimeoutRecordOneEscalation() throws Exception {
        stations.saveAndFlush(new RadioStation(null,"Test","T",500,19,72,"Good"));
        String token=bearer();
        mvc.perform(post("/api/sos/start").header("Authorization",token).contentType(APPLICATION_JSON)
                .content(SOS)).andExpect(status().isOk());
        outbox.publish();
        mvc.perform(get("/api/incidents").header("Authorization",token))
                .andExpect(jsonPath("$[0].status").value("NOTIFIED"));
        db.sql("update sos_incidents set created_at=now()-interval '11 minutes'").update();
        workflow.escalate();
        workflow.escalate();
        outbox.publish();
        assertThat(outbox.failed()).isEmpty();
        assertThat(db.sql("select count(*) from notifications").query(Integer.class).single()).isEqualTo(3);
        assertThat(db.sql("select count(*) from incident_events where state='ESCALATED'")
                .query(Integer.class).single()).isOne();
    }

    @Test
    void signUpCannotChooseAdminAndRoleChangeRevokesSessions() throws Exception {
        var credentials=new Accounts.Credentials("owner@example.org","test-password-123");
        accounts.register(credentials);
        db.sql("update accounts set role='ADMIN' where email=?").param(credentials.email()).update();
        String admin="Bearer "+accounts.login(credentials).accessToken();
        String old=bearer();
        long id=db.sql("select id from accounts where role='FISHERMAN'").query(Long.class).single();
        mvc.perform(put("/api/admin/users/"+id+"/role?role=RESEARCHER").header("Authorization",admin))
                .andExpect(status().isOk());
        mvc.perform(get("/api/vessels").header("Authorization",old)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users").header("Authorization",admin)).andExpect(status().isOk());
        mvc.perform(post("/api/research/observations").header("Authorization",admin).contentType(APPLICATION_JSON)
                .content("""
                  {"species":"Example","region":"IN","date":"2024-01-01","sightings":12,"source":"https://example.org"}
                  """)).andExpect(status().isOk());
    }
}
