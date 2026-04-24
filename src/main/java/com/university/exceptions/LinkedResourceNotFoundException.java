package com.university.exceptions;

/**
 * Part 5.2 — Thrown when a POST /sensors supplies a roomId that does
 * not reference an existing Room in the store.
 * Mapped to HTTP 422 Unprocessable Entity by LinkedResourceNotFoundExceptionMapper.
 */
public class LinkedResourceNotFoundException extends RuntimeException {
    public LinkedResourceNotFoundException(String message) {
        super(message);
    }
}
