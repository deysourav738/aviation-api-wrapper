package com.aviation.wrapper.support.exception;

public class AirportNotFoundException extends RuntimeException {

    public AirportNotFoundException(String icao) {
        super("No airport found for ICAO code " + icao);
    }
}
