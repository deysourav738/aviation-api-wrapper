package com.aviation.wrapper.controller;

import com.aviation.wrapper.controller.dto.AirportResponse;
import com.aviation.wrapper.domain.AirportDetails;
import com.aviation.wrapper.service.AirportLookupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/airports")
@Tag(name = "Airports", description = "Airport lookup operations")
public class AirportController {

    private final AirportLookupService airportLookupService;

    public AirportController(AirportLookupService airportLookupService) {
        this.airportLookupService = airportLookupService;
    }

    @GetMapping("/{icao}")
    @Operation(summary = "Fetch airport details by ICAO code")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Airport found"),
            @ApiResponse(responseCode = "400", description = "Invalid ICAO code", content = @Content),
            @ApiResponse(responseCode = "404", description = "Airport not found", content = @Content),
            @ApiResponse(responseCode = "503", description = "Upstream service unavailable", content = @Content)
    })
    public AirportResponse getAirport(
            @PathVariable
            @Pattern(regexp = "^[A-Z]{4}$", message = "ICAO code must be exactly four uppercase letters")
            String icao) {
        AirportDetails airportDetails = airportLookupService.lookup(icao);
        return AirportResponse.from(airportDetails);
    }
}
