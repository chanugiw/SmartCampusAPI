package com.university.exceptions.mappers;

import com.university.models.ApiError;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Part 5.4 — Global catch-all exception mapper.
 *
 * Intercepts ANY Throwable not handled by a more specific mapper
 * (e.g. NullPointerException, IndexOutOfBoundsException) and returns a
 * generic HTTP 500 Internal Server Error with a sanitised JSON body.
 *
 * Security rationale: the actual exception detail is logged server-side only.
 * The client NEVER receives a stack trace, which would otherwise reveal:
 *  - internal package/class names and code paths
 *  - library names and version numbers (useful for targeted CVE exploits)
 *  - file system paths and server configuration
 *  - logic flow that attackers can use to craft further attacks
 */
@Provider
public class GlobalThrowableExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger logger =
            Logger.getLogger(GlobalThrowableExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        // Log full detail server-side for developers
        logger.log(Level.SEVERE, "Unhandled exception caught by global mapper", ex);

        // Return a sanitised response — no internal details exposed to the client
        ApiError error = new ApiError(
            Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
            "INTERNAL_SERVER_ERROR",
            "An unexpected error occurred. Please contact the API administrator."
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
