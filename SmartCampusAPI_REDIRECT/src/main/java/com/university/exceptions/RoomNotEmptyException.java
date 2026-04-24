package com.university.exceptions;

/**
 * Part 5.1 — Thrown when a DELETE /rooms/{id} is attempted on a room
 * that still has sensors assigned to it.
 * Mapped to HTTP 409 Conflict by RoomNotEmptyExceptionMapper.
 */
public class RoomNotEmptyException extends RuntimeException {
    public RoomNotEmptyException(String message) {
        super(message);
    }
}
