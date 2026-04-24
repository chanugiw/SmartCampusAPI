package com.university.filters;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.util.logging.Logger;

/**
 * Part 5.5 — Cross-cutting API observability filter.
 *
 * Implements BOTH ContainerRequestFilter and ContainerResponseFilter so that
 * every HTTP interaction is logged without touching individual resource methods.
 *
 * Using JAX-RS filters for cross-cutting concerns (logging, authentication,
 * CORS, rate-limiting) is superior to manual Logger.info() calls in each
 * resource method because:
 *  - A single filter applies uniformly to every endpoint — no code duplication.
 *  - Adding new resources automatically gains the logging behaviour.
 *  - Concerns are properly separated: resource classes focus on business logic.
 *  - Filters can be enabled/disabled or reordered at the framework level.
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger logger = Logger.getLogger(LoggingFilter.class.getName());

    /** Logs the HTTP method and request URI for every incoming request. */
    @Override
    public void filter(ContainerRequestContext requestContext) {
        String method = requestContext.getMethod();
        String uri    = requestContext.getUriInfo().getRequestUri().toString();
        logger.info(String.format("[REQUEST]  %s %s", method, uri));
    }

    /** Logs the final HTTP status code for every outgoing response. */
    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) {
        int status = responseContext.getStatus();
        String method = requestContext.getMethod();
        String path   = requestContext.getUriInfo().getPath();
        logger.info(String.format("[RESPONSE] %s %s → %d", method, path, status));
    }
}
