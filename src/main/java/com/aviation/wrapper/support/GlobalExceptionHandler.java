package com.aviation.wrapper.support;

import com.aviation.wrapper.support.exception.AirportNotFoundException;
import com.aviation.wrapper.support.exception.UpstreamRateLimitException;
import com.aviation.wrapper.support.exception.UpstreamServiceException;
import jakarta.validation.ConstraintViolationException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AirportNotFoundException.class)
    ResponseEntity<ApiError> handleAirportNotFound(AirportNotFoundException exception, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "AIRPORT_NOT_FOUND", exception.getMessage(), request);
    }

    @ExceptionHandler({
            ConstraintViolationException.class,
            HandlerMethodValidationException.class,
            MethodArgumentNotValidException.class
    })
    ResponseEntity<ApiError> handleValidation(Exception exception, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_ICAO_CODE", "ICAO code must be exactly four uppercase letters", request);
    }

    @ExceptionHandler(UpstreamRateLimitException.class)
    ResponseEntity<ApiError> handleUpstreamRateLimit(UpstreamRateLimitException exception, HttpServletRequest request) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "UPSTREAM_RATE_LIMITED", exception.getMessage(), request);
    }

    @ExceptionHandler(UpstreamServiceException.class)
    ResponseEntity<ApiError> handleUpstreamService(UpstreamServiceException exception, HttpServletRequest request) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "UPSTREAM_UNAVAILABLE", exception.getMessage(), request);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String code, String message, HttpServletRequest request) {
        ApiError apiError = new ApiError(
                Instant.now(),
                status.value(),
                code,
                message,
                request.getRequestURI(),
                MDC.get(RequestIdFilter.MDC_KEY));
        return ResponseEntity.status(status).body(apiError);
    }
}
