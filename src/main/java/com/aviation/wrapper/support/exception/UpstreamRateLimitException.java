package com.aviation.wrapper.support.exception;

public class UpstreamRateLimitException extends RuntimeException {

    public UpstreamRateLimitException(String message) {
        super(message);
    }

    public UpstreamRateLimitException(String message, Throwable cause) {
        super(message, cause);
    }
}
