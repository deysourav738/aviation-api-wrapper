package com.aviation.wrapper.service;

import com.aviation.wrapper.domain.AirportDetails;
import com.aviation.wrapper.provider.AirportDataProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class AirportLookupService {

    private final AirportDataProvider airportDataProvider;

    public AirportLookupService(AirportDataProvider airportDataProvider) {
        this.airportDataProvider = airportDataProvider;
    }

    @Cacheable(cacheNames = "airports", key = "#icao")
    public AirportDetails lookup(String icao) {
        return airportDataProvider.fetchByIcao(icao);
    }
}
