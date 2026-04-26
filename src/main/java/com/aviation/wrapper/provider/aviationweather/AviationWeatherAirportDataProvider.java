package com.aviation.wrapper.provider.aviationweather;

import com.aviation.wrapper.config.AviationWeatherProperties;
import com.aviation.wrapper.domain.AirportDetails;
import com.aviation.wrapper.provider.AirportDataProvider;
import com.aviation.wrapper.support.exception.AirportNotFoundException;
import com.aviation.wrapper.support.exception.UpstreamRateLimitException;
import com.aviation.wrapper.support.exception.UpstreamServiceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
public class AviationWeatherAirportDataProvider implements AirportDataProvider {

    private static final Logger log = LoggerFactory.getLogger(AviationWeatherAirportDataProvider.class);
    private static final ParameterizedTypeReference<List<AviationWeatherAirportRecord>> AIRPORT_LIST_TYPE =
            new ParameterizedTypeReference<>() {};

    private final WebClient aviationWeatherWebClient;
    private final AviationWeatherProperties properties;

    public AviationWeatherAirportDataProvider(WebClient aviationWeatherWebClient, AviationWeatherProperties properties) {
        this.aviationWeatherWebClient = aviationWeatherWebClient;
        this.properties = properties;
    }

    @Override
    @Retry(name = "aviationWeather")
    @CircuitBreaker(name = "aviationWeather")
    public AirportDetails fetchByIcao(String icao) {
        String normalizedIcao = icao.toUpperCase(Locale.ROOT);

        try {
            List<AviationWeatherAirportRecord> airports = aviationWeatherWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(properties.airportPath())
                            .queryParam("ids", normalizedIcao)
                            .queryParam("format", "json")
                            .build())
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response -> map4xx(normalizedIcao, response.statusCode()))
                    .onStatus(HttpStatusCode::is5xxServerError, response -> map5xx(normalizedIcao, response.statusCode()))
                    .bodyToMono(AIRPORT_LIST_TYPE)
                    .switchIfEmpty(Mono.error(new AirportNotFoundException(normalizedIcao)))
                    .block();

            if (airports == null || airports.isEmpty()) {
                throw new AirportNotFoundException(normalizedIcao);
            }

            return toDomain(airports.getFirst());
        } catch (AirportNotFoundException | UpstreamRateLimitException | UpstreamServiceException exception) {
            throw exception;
        } catch (WebClientResponseException exception) {
            throw mapHttpException(normalizedIcao, exception);
        } catch (WebClientRequestException exception) {
            throw new UpstreamServiceException("Unable to reach airport data provider", exception);
        }
    }

    private Mono<? extends Throwable> map4xx(String icao, HttpStatusCode statusCode) {
        if (statusCode.value() == 404 || statusCode.value() == 204) {
            return Mono.error(new AirportNotFoundException(icao));
        }
        if (statusCode.value() == 429) {
            return Mono.error(new UpstreamRateLimitException("Airport data provider rate limit exceeded"));
        }
        return Mono.error(new UpstreamServiceException("Airport data provider rejected the request"));
    }

    private Mono<? extends Throwable> map5xx(String icao, HttpStatusCode statusCode) {
        log.warn("Upstream AviationWeather error for ICAO {} with status {}", icao, statusCode.value());
        return Mono.error(new UpstreamServiceException("Airport data provider is temporarily unavailable"));
    }

    private RuntimeException mapHttpException(String icao, WebClientResponseException exception) {
        if (exception.getStatusCode().value() == 404 || exception.getStatusCode().value() == 204) {
            return new AirportNotFoundException(icao);
        }
        if (exception.getStatusCode().value() == 429) {
            return new UpstreamRateLimitException("Airport data provider rate limit exceeded", exception);
        }
        if (exception.getStatusCode().is5xxServerError()) {
            return new UpstreamServiceException("Airport data provider is temporarily unavailable", exception);
        }
        return new UpstreamServiceException("Unexpected upstream response received", exception);
    }

    private AirportDetails toDomain(AviationWeatherAirportRecord record) {
        List<AirportDetails.Runway> runways = record.runways() == null
                ? List.of()
                : record.runways().stream()
                        .map(runway -> new AirportDetails.Runway(runway.id(), runway.dimension(), runway.surface()))
                        .toList();

        return new AirportDetails(
                record.icaoId(),
                record.iataId(),
                record.faaId(),
                normalizeName(record.name()),
                extractCity(record.name()),
                record.state(),
                record.country(),
                safeDouble(record.lat()),
                safeDouble(record.lon()),
                record.elev(),
                record.magdec(),
                record.source(),
                record.type(),
                "T".equalsIgnoreCase(record.tower()),
                runways);
    }

    private String normalizeName(String value) {
        return value == null ? null : value.trim().replaceAll("\\s{2,}", " ");
    }

    private String extractCity(String name) {
        if (name == null || !name.contains("/")) {
            return null;
        }
        return Arrays.stream(name.split("/", 2))
                .findFirst()
                .map(String::trim)
                .filter(part -> !part.isBlank())
                .orElse(null);
    }

    private double safeDouble(Double value) {
        return value == null ? 0.0d : value;
    }
}
