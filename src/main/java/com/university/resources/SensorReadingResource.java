package com.university.resources;

import com.university.exceptions.SensorUnavailableException;
import com.university.models.Sensor;
import com.university.models.SensorReading;
import com.university.store.InMemoryStore;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Part 4 — Sub-Resource for Sensor Reading History
 *
 * This class is NOT a root resource — it is instantiated by the sub-resource
 * locator in SensorResource and therefore must NOT be registered in RestConfig.
 *
 * Effective paths (resolved relative to the locator):
 *   GET  /api/v1/sensors/{sensorId}/readings       — reading history
 *   POST /api/v1/sensors/{sensorId}/readings       — append a new reading
 */
@Produces(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;
    private final InMemoryStore store;

    public SensorReadingResource(String sensorId, InMemoryStore store) {
        this.sensorId = sensorId;
        this.store = store;
    }

    /** GET — return the full reading history for this sensor. */
    @GET
    public List<SensorReading> getReadings() {
        return store.getOrCreateReadings(sensorId);
    }

    /**
     * POST — append a new reading.
     *
     * Side effect (Part 4.2): updates the parent Sensor's currentValue field so
     * that the live sensor state is always consistent with the most recent reading.
     *
     * State constraint (Part 5.3): sensors in MAINTENANCE status cannot accept
     * new readings — throws SensorUnavailableException → 403 Forbidden.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading incoming, @Context UriInfo uriInfo) {
        if (incoming == null || incoming.getValue() == null) {
            throw new BadRequestException("Reading payload must include a numeric 'value' field.");
        }

        Sensor parent = store.getSensors().get(sensorId);
        if (parent == null) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }

        if ("MAINTENANCE".equalsIgnoreCase(parent.getStatus())) {
            throw new SensorUnavailableException(
                "Sensor '" + sensorId + "' is currently in MAINTENANCE mode and cannot accept new readings.");
        }

        if ("OFFLINE".equalsIgnoreCase(parent.getStatus())) {
            throw new SensorUnavailableException(
                "Sensor '" + sensorId + "' is OFFLINE and cannot accept new readings.");
        }

        long timestamp = (incoming.getTimestamp() != null)
                ? incoming.getTimestamp()
                : System.currentTimeMillis();

        String readingId = UUID.randomUUID().toString();
        SensorReading created = new SensorReading(readingId, sensorId, incoming.getValue(), timestamp);
        store.getOrCreateReadings(sensorId).add(created);

        // Side-effect: keep parent sensor's currentValue in sync
        parent.setCurrentValue(created.getValue());

        URI location = uriInfo.getAbsolutePathBuilder().path(readingId).build();
        return Response.created(location).entity(created).build();
    }
}
