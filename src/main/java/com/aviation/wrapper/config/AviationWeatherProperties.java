package com.aviation.wrapper.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "aviation-weather")
public record AviationWeatherProperties(
        @NotBlank String baseUrl,
        @NotBlank String airportPath,
        @NotBlank String userAgent,
        Duration timeout,
        @Min(1) long cacheTtlMinutes) {

    public AviationWeatherProperties {
        timeout = timeout == null ? Duration.ofSeconds(3) : timeout;
    }
}
