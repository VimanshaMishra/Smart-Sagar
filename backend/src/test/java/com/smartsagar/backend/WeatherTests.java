package com.smartsagar.backend;

import com.smartsagar.backend.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class WeatherTests {
    @Test
    void invalidDataIsNotCachedAndServerFailureIsRetried() {
        var builder=RestClient.builder().baseUrl("https://example.org");
        var mock=MockRestServiceServer.bindTo(builder).build();
        var db=mock(JdbcClient.class,RETURNS_DEEP_STUBS);
        var service=new WeatherService(builder.build(),null,null,db);
        mock.expect(anything()).andRespond(withSuccess("{}",MediaType.APPLICATION_JSON));
        mock.expect(anything()).andRespond(withServerError());
        mock.expect(anything()).andRespond(withSuccess("""
                {"current":{"time":"2026-01-02T00:00","temperature_2m":25,"weather_code":3,"wind_speed_10m":42}}
                """,MediaType.APPLICATION_JSON));
        assertThatThrownBy(()->service.getWeatherForLocation(12,70)).isInstanceOf(ResponseStatusException.class);
        assertThat(service.getWeatherForLocation(12,70).isStormAlert()).isTrue();
        assertThat(service.getWeatherForLocation(12,70).getWindSpeed()).isEqualTo(42);
        mock.verify();
    }
}
