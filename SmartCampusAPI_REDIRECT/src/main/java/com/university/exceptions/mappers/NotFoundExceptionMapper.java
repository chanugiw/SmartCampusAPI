package com.university.exceptions.mappers;

import com.university.models.ApiError;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/** Maps JAX-RS NotFoundException → structured JSON 404. */
@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException ex) {
        ApiError error = new ApiError(404, "NOT_FOUND", ex.getMessage());
        return Response.status(404)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
