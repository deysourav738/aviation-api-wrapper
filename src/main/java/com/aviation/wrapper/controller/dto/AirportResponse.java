package com.aviation.wrapper.controller.dto;

import com.aviation.wrapper.domain.AirportDetails;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Airport details exposed by the wrapper API")
public record AirportResponse(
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
        List<RunwayResponse> runways) {

    public static AirportResponse from(AirportDetails airportDetails) {
        List<RunwayResponse> mappedRunways = airportDetails.runways().stream()
                .map(runway -> new RunwayResponse(runway.identifier(), runway.dimension(), runway.surface()))
                .toList();

        return new AirportResponse(
                airportDetails.icao(),
                airportDetails.iata(),
                airportDetails.faa(),
                airportDetails.name(),
                airportDetails.city(),
                airportDetails.state(),
                airportDetails.country(),
                airportDetails.latitude(),
                airportDetails.longitude(),
                airportDetails.elevationFt(),
                airportDetails.magneticDeclination(),
                airportDetails.source(),
                airportDetails.type(),
                airportDetails.hasTower(),
                mappedRunways);
    }

    public record RunwayResponse(String identifier, String dimension, String surface) {
    }
}
