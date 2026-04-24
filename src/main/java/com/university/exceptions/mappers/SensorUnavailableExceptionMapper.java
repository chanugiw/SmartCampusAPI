package com.university.exceptions.mappers;

import com.university.exceptions.SensorUnavailableException;
import com.university.models.ApiError;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Part 5.3 — Maps SensorUnavailableException → HTTP 403 Forbidden.
 * Triggered when posting a reading to a MAINTENANCE or OFFLINE sensor.
 */
@Provider
public class SensorUnavailableExceptionMapper
        implements ExceptionMapper<SensorUnavailableException> {

    @Override
    public Response toResponse(SensorUnavailableException ex) {
        ApiError error = new ApiError(
            Response.Status.FORBIDDEN.getStatusCode(),
            "SENSOR_UNAVAILABLE",
            ex.getMessage()
        );
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
