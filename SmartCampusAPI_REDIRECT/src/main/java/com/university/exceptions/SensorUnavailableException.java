package com.university.exceptions;

/**
 * Part 5.3 — Thrown when a POST to /sensors/{id}/readings is attempted on a
 * sensor whose status is "MAINTENANCE" or "OFFLINE".
 * Mapped to HTTP 403 Forbidden by SensorUnavailableExceptionMapper.
 */
public class SensorUnavailableException extends RuntimeException {
    public SensorUnavailableException(String message) {
        super(message);
    }
}
