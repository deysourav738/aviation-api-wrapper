package com.aviation.wrapper.domain;

import java.util.List;

public record AirportDetails(
        String icao,
        String iata,
        String faa,
        String name,
        String city,
        String state,
        String country,
        double latitude,
        double longitude,
        Integer elevationFt,
        String magneticDeclination,
        String source,
        String type,
        Boolean hasTower,
        List<Runway> runways) {

    public record Runway(String identifier, String dimension, String surface) {
    }
}
