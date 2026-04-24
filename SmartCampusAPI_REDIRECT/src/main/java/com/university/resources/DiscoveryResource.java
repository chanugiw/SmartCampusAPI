package com.university.resources;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Part 1.2 — Discovery Endpoint
 * GET /api/v1  →  returns API metadata including versioning, contact and resource map (HATEOAS links).
 */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    @GET
    public Map<String, Object> getApiInfo() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("name", "Smart Campus Sensor & Room Management API");
        response.put("version", "1.0.0");
        response.put("status", "running");
        response.put("description",
                "RESTful API for managing campus Rooms and Sensors as part of the Smart Campus initiative.");

        Map<String, String> contact = new LinkedHashMap<>();
        contact.put("module", "5COSC022W Client-Server Architectures 2025/26");
        contact.put("supportEmail", "api-support@smartcampus.university.ac.uk");
        contact.put("administrator", "Campus Facilities Management");
        response.put("contact", contact);

        // HATEOAS-style resource map — clients can discover all entry points without
        // relying on static out-of-band documentation.
        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("rooms",    "/api/v1/rooms");
        resources.put("sensors",  "/api/v1/sensors");
        resources.put("sensorReadings", "/api/v1/sensors/{sensorId}/readings");
        response.put("resources", resources);

        return response;
    }
}
