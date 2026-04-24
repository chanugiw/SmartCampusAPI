package com.university.resources;

import com.university.exceptions.LinkedResourceNotFoundException;
import com.university.models.Sensor;
import com.university.store.InMemoryStore;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Part 3 — Sensor Operations & Linking
 * Base path: /api/v1/sensors
 *
 * GET  /sensors              — list all sensors (optional ?type= filter)
 * GET  /sensors/{id}         — fetch a single sensor
 * POST /sensors              — register a new sensor (validates roomId existence)
 * Sub-resource locator:
 *      /sensors/{id}/readings → delegates to SensorReadingResource
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final InMemoryStore store = InMemoryStore.getInstance();

    /**
     * GET /sensors  or  GET /sensors?type=CO2
     *
     * @QueryParam is used (not a path segment) because filtering is a search
     * concern, not a new resource hierarchy level.  The canonical collection
     * is /sensors; the type parameter narrows the view of that collection.
     */
    @GET
    public Collection<Sensor> getSensors(@QueryParam("type") String type) {
        if (type == null || type.isBlank()) {
            return store.getSensors().values();
        }
        String filter = type.toLowerCase(Locale.ROOT).trim();
        List<Sensor> result = new ArrayList<>();
        for (Sensor s : store.getSensors().values()) {
            if (s.getType() != null && s.getType().toLowerCase(Locale.ROOT).equals(filter)) {
                result.add(s);
            }
        }
        return result;
    }

    /** GET /sensors/{id} */
    @GET
    @Path("/{id}")
    public Sensor getSensorById(@PathParam("id") String id) {
        Sensor sensor = store.getSensors().get(id);
        if (sensor == null) {
            throw new NotFoundException("Sensor not found: " + id);
        }
        return sensor;
    }

    /**
     * POST /sensors — register a new sensor.
     * Validates that the supplied roomId refers to an existing Room;
     * if not, throws LinkedResourceNotFoundException → 422 Unprocessable Entity.
     *
     * @Consumes(APPLICATION_JSON): if a client sends text/plain or application/xml
     * JAX-RS raises NotSupportedException (HTTP 415), handled by NotSupportedExceptionMapper.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor incoming, @Context UriInfo uriInfo) {
        if (incoming == null || incoming.getRoomId() == null || incoming.getRoomId().isBlank()) {
            throw new BadRequestException("Sensor payload must include a non-empty 'roomId' field.");
        }

        // Referential integrity: roomId must point to an existing Room
        if (!store.getRooms().containsKey(incoming.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                "The roomId '" + incoming.getRoomId() + "' does not reference an existing room. " +
                "Create the room first before registering a sensor in it.");
        }

        if (incoming.getStatus() == null || incoming.getStatus().isBlank()) {
            incoming.setStatus("ACTIVE");
        }

        String id = UUID.randomUUID().toString();
        Sensor sensor = new Sensor(
            id,
            incoming.getRoomId(),
            incoming.getType(),
            incoming.getStatus(),
            incoming.getCurrentValue() != null ? incoming.getCurrentValue() : 0.0
        );
        store.getSensors().put(id, sensor);

        // Keep the Room's sensorIds list in sync
        com.university.models.Room room = store.getRooms().get(sensor.getRoomId());
        if (room != null) {
            room.getSensorIds().add(id);
        }

        URI location = uriInfo.getAbsolutePathBuilder().path(id).build();
        return Response.created(location).entity(sensor).build();
    }

    /**
     * Sub-Resource Locator — Part 4.1
     * Delegates /sensors/{id}/readings to a dedicated SensorReadingResource class.
     * No HTTP method annotation — JAX-RS treats this as a locator, not a direct handler.
     */
    @Path("/{id}/readings")
    public SensorReadingResource getReadingsResource(@PathParam("id") String sensorId) {
        // Validate sensor existence before delegating
        if (!store.getSensors().containsKey(sensorId)) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }
        return new SensorReadingResource(sensorId, store);
    }
}
