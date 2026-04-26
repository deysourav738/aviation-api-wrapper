package com.aviation.wrapper.provider;

import com.aviation.wrapper.domain.AirportDetails;

public interface AirportDataProvider {

    AirportDetails fetchByIcao(String icao);
}
