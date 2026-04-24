package com.university.resources;

import com.university.exceptions.RoomNotEmptyException;
import com.university.models.Room;
import com.university.models.Sensor;
import com.university.store.InMemoryStore;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Collection;
import java.util.UUID;

/**
 * Part 2 — Room Management
 * Base path: /api/v1/rooms
 *
 * GET    /rooms          — list all rooms
 * POST   /rooms          — create a room (returns 201 + Location header)
 * GET    /rooms/{id}     — fetch a single room
 * DELETE /rooms/{id}     — delete room; blocked (409) if sensors are still assigned
 */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final InMemoryStore store = InMemoryStore.getInstance();

    /** GET /rooms — return all rooms. */
    @GET
    public Collection<Room> getAllRooms() {
        return store.getRooms().values();
    }

    /** GET /rooms/{id} — return one room or 404. */
    @GET
    @Path("/{id}")
    public Room getRoomById(@PathParam("id") String id) {
        Room room = store.getRooms().get(id);
        if (room == null) {
            throw new NotFoundException("Room not found: " + id);
        }
        return room;
    }

    /**
     * POST /rooms — create a new room.
     * Returns 201 Created with a Location header pointing to the new resource.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createRoom(Room incoming, @Context UriInfo uriInfo) {
        if (incoming == null || incoming.getName() == null || incoming.getName().isBlank()) {
            throw new BadRequestException("Room payload must include a non-empty 'name' field.");
        }

        String id = UUID.randomUUID().toString();
        Room room = new Room(id, incoming.getName(), incoming.getCapacity());
        store.getRooms().put(id, room);

        URI location = uriInfo.getAbsolutePathBuilder().path(id).build();
        return Response.created(location).entity(room).build();
    }

    /**
     * DELETE /rooms/{id}
     *
     * Idempotency: if the room is already gone, return 204 (not 404) so that
     * repeated DELETE calls for the same ID always produce the same observable
     * outcome — the resource does not exist.
     *
     * Business constraint: a room that still has sensors assigned cannot be
     * deleted; the request is rejected with 409 Conflict (RoomNotEmptyException).
     */
    @DELETE
    @Path("/{id}")
    public Response deleteRoom(@PathParam("id") String id) {
        Room existing = store.getRooms().get(id);
        if (existing == null) {
            // Idempotent: already absent → success
            return Response.noContent().build();
        }

        // Check whether any sensor still references this room
        for (Sensor sensor : store.getSensors().values()) {
            if (id.equals(sensor.getRoomId())) {
                throw new RoomNotEmptyException(
                    "Room '" + id + "' cannot be deleted because it still has sensors assigned. " +
                    "Reassign or remove all sensors before decommissioning this room.");
            }
        }

        store.getRooms().remove(id);
        return Response.noContent().build();
    }
}
