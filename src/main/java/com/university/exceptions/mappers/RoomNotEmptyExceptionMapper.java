package com.university.exceptions.mappers;

import com.university.exceptions.RoomNotEmptyException;
import com.university.models.ApiError;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Part 5.1 — Maps RoomNotEmptyException → HTTP 409 Conflict.
 * Returned when a room with active sensors is targeted for deletion.
 */
@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {

    @Override
    public Response toResponse(RoomNotEmptyException ex) {
        ApiError error = new ApiError(
            Response.Status.CONFLICT.getStatusCode(),
            "ROOM_NOT_EMPTY",
            ex.getMessage()
        );
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
