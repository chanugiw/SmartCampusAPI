package com.university.exceptions.mappers;

import com.university.models.ApiError;

import javax.ws.rs.NotSupportedException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Maps NotSupportedException → HTTP 415 Unsupported Media Type.
 *
 * JAX-RS automatically raises NotSupportedException when a client sends a
 * request with a Content-Type that does not match any @Consumes annotation
 * on the target method.  For example, POSTing with Content-Type: text/plain
 * when the endpoint declares @Consumes(APPLICATION_JSON) will trigger this mapper,
 * returning a clean JSON error instead of a raw server error page.
 */
@Provider
public class NotSupportedExceptionMapper implements ExceptionMapper<NotSupportedException> {

    @Override
    public Response toResponse(NotSupportedException ex) {
        ApiError error = new ApiError(
            Response.Status.UNSUPPORTED_MEDIA_TYPE.getStatusCode(),
            "UNSUPPORTED_MEDIA_TYPE",
            "Content-Type not supported. This API only accepts application/json."
        );
        return Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
