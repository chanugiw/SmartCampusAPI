package com.university.exceptions.mappers;

import com.university.exceptions.LinkedResourceNotFoundException;
import com.university.models.ApiError;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Part 5.2 — Maps LinkedResourceNotFoundException → HTTP 422 Unprocessable Entity.
 *
 * 422 is semantically more accurate than 404 here: the request URI is valid and
 * the JSON payload is well-formed, but it contains a reference (roomId) to a
 * resource that does not exist.  404 would imply the endpoint itself was not found,
 * which is misleading.  422 tells the client that the payload was understood but
 * could not be processed due to a failed dependency constraint.
 */
@Provider
public class LinkedResourceNotFoundExceptionMapper
        implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {
        ApiError error = new ApiError(422, "UNPROCESSABLE_REFERENCE", ex.getMessage());
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
