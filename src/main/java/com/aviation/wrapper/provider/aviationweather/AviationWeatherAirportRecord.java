package com.aviation.wrapper.provider.aviationweather;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AviationWeatherAirportRecord(
        @JsonProperty("icaoId") String icaoId,
        @JsonProperty("iataId") String iataId,
        @JsonProperty("faaId") String faaId,
        String name,
        String state,
        String country,
        String source,
        String type,
        Double lat,
        Double lon,
        Integer elev,
        String magdec,
        String tower,
        List<RunwayRecord> runways) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RunwayRecord(
            @JsonProperty("id") String id,
            @JsonProperty("dimension") String dimension,
            @JsonProperty("surface") String surface) {
    }
}
