package com.university;

import javax.ws.rs.core.Application;
import java.util.HashSet;
import java.util.Set;

/**
 * JAX-RS Application configuration class.
 * web.xml handles the /api/v1/* mapping via the Jersey ServletContainer.
 * @ApplicationPath is intentionally omitted to avoid double-mapping with web.xml.
 */
public class RestConfig extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();

        // Root Resources
        classes.add(com.university.resources.DiscoveryResource.class);
        classes.add(com.university.resources.RoomResource.class);
        classes.add(com.university.resources.SensorResource.class);

        // Exception Mappers
        classes.add(com.university.exceptions.mappers.RoomNotEmptyExceptionMapper.class);
        classes.add(com.university.exceptions.mappers.LinkedResourceNotFoundExceptionMapper.class);
        classes.add(com.university.exceptions.mappers.SensorUnavailableExceptionMapper.class);
        classes.add(com.university.exceptions.mappers.NotFoundExceptionMapper.class);
        classes.add(com.university.exceptions.mappers.NotSupportedExceptionMapper.class);
        classes.add(com.university.exceptions.mappers.GlobalThrowableExceptionMapper.class);

        // Filters
        classes.add(com.university.filters.LoggingFilter.class);

        return classes;
    }
}
