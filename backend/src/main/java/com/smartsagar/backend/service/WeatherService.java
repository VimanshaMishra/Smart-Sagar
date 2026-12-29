package com.smartsagar.backend.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.smartsagar.backend.dto.WeatherResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import io.github.resilience4j.circuitbreaker.*;
import io.github.resilience4j.retry.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.HttpServerErrorException;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class WeatherService {
    private final RestClient weatherClient;
    private final StringRedisTemplate redis;
    private final JsonMapper mapper;
    private final JdbcClient db;
    @Value("${smartsagar.redis}") boolean shared;
    private final CircuitBreaker breaker = CircuitBreaker.of("open-meteo", CircuitBreakerConfig.custom()
            .slidingWindowSize(10).minimumNumberOfCalls(5).waitDurationInOpenState(Duration.ofSeconds(30)).build());
    private final Retry retry = Retry.of("forecast",RetryConfig.custom().maxAttempts(2)
            .waitDuration(Duration.ofMillis(150)).retryExceptions(ResourceAccessException.class,HttpServerErrorException.class).build());
    private final Cache<Location, WeatherResponseDTO> forecasts = Caffeine.newBuilder()
            .maximumSize(1000).expireAfterWrite(Duration.ofMinutes(5)).build();

    private record Location(double lat, double lng) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Forecast(Current current) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Current(String time, @JsonProperty("temperature_2m") Double temperature,
                           @JsonProperty("wind_speed_10m") Double wind,
                           @JsonProperty("weather_code") Integer code) {}

    public WeatherResponseDTO getWeatherForLocation(double lat, double lng) {
        // Coalesce concurrent requests for the same location. Failed loads are never cached.
        return forecasts.get(new Location(lat, lng), this::fetch);
    }

    private WeatherResponseDTO fetch(Location point) {
        String key = "sagar:weather:v1:"+point.lat()+":"+point.lng();
        if (shared) {
            try {
                String value=redis.opsForValue().get(key);
                if (value!=null) return mapper.readValue(value,WeatherResponseDTO.class);
            } catch (org.springframework.dao.DataAccessException | tools.jackson.core.JacksonException ignored) {
                // Redis is optional. Use the provider when it is unavailable.
            }
        }
        var weather = lookup(point);
        db.sql("""
                insert into weather_snapshots values(?,?,?,?,?,?) on conflict do nothing
                """).params(point.lat(),point.lng(),java.sql.Timestamp.from(weather.getObservedAt()),
                        weather.getTemperature(),weather.getWindSpeed(),weather.getCondition()).update();
        if (shared) {
            try { redis.opsForValue().set(key,mapper.writeValueAsString(weather),Duration.ofMinutes(5)); }
            catch (org.springframework.dao.DataAccessException ignored) { /* local cache still applies */ }
        }
        return weather;
    }

    private WeatherResponseDTO lookup(Location point) {
        Forecast forecast;
        try {
            forecast = breaker.executeSupplier(() -> retry.executeSupplier(() -> weatherClient.get()
                    .uri("/v1/forecast?latitude={lat}&longitude={lng}&current=temperature_2m,wind_speed_10m,weather_code",
                            point.lat(), point.lng())
                    .retrieve().body(Forecast.class)));
        } catch (RestClientException | CallNotPermittedException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Weather provider unavailable.", ex);
        }
        Current current = forecast == null ? null : forecast.current();
        if (current == null || current.temperature() == null || !Double.isFinite(current.temperature())
                || current.wind() == null || !Double.isFinite(current.wind()) || current.wind() < 0
                || current.code() == null || current.code() < 0 || current.code() > 99) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Incomplete weather data.");
        }

        Instant time;
        try { time = LocalDateTime.parse(current.time()).toInstant(ZoneOffset.UTC); }
        catch (DateTimeException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Missing observation time.");
        }
        String risk = current.wind() < 20 ? "Low" : current.wind() < 40 ? "Moderate" : "High";
        return new WeatherResponseDTO(point.lat(), point.lng(), current.temperature(), current.wind(),
                condition(current.code()), risk, current.wind() > 40,time,"Open-Meteo");
    }

    private String condition(int code) {
        return switch (code) {
            case 0 -> "Clear Sky";
            case 1, 2, 3 -> "Partly Cloudy";
            case 45, 48 -> "Foggy";
            case 51, 53, 55, 56, 57, 61, 63, 65, 66, 67 -> "Rainy";
            case 71, 73, 75, 77, 85, 86 -> "Snow";
            case 80, 81, 82 -> "Showers";
            case 95, 96, 99 -> "Thunderstorm";
            default -> "Unknown";
        };
    }
}
