package com.university.store;

import com.university.models.Room;
import com.university.models.Sensor;
import com.university.models.SensorReading;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Singleton in-memory data store.
 *
 * JAX-RS resource classes are request-scoped by default (a new instance per request),
 * so shared state must live outside them.  This singleton holds all Maps in
 * thread-safe ConcurrentHashMap / CopyOnWriteArrayList structures to prevent
 * race conditions when multiple requests arrive simultaneously.
 */
public final class InMemoryStore {

    private static final InMemoryStore INSTANCE = new InMemoryStore();

    private final Map<String, Room>                rooms    = new ConcurrentHashMap<>();
    private final Map<String, Sensor>              sensors  = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    private InMemoryStore() {
        seedDemoData();
    }

    /** Pre-loads 2 rooms and 3 sensors so the Postman demo starts with data. */
    private void seedDemoData() {
        // Rooms
        Room r1 = new Room("LIB-301",  "Library Quiet Study", 40);
        Room r2 = new Room("LAB-101",  "Computer Science Lab", 30);
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);

        // Sensors
        Sensor s1 = new Sensor("TEMP-001", "LIB-301", "Temperature", "ACTIVE",  21.5);
        Sensor s2 = new Sensor("CO2-001",  "LIB-301", "CO2",         "ACTIVE",  412.0);
        Sensor s3 = new Sensor("OCC-001",  "LAB-101", "Occupancy",   "MAINTENANCE", 0.0);
        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);

        // Keep Room sensorIds lists in sync
        r1.getSensorIds().add(s1.getId());
        r1.getSensorIds().add(s2.getId());
        r2.getSensorIds().add(s3.getId());

        // Seed one reading for TEMP-001
        SensorReading rd1 = new SensorReading("READ-001", "TEMP-001", 21.5, System.currentTimeMillis());
        getOrCreateReadings("TEMP-001").add(rd1);
    }

    public static InMemoryStore getInstance() { return INSTANCE; }

    public Map<String, Room>    getRooms()   { return rooms; }
    public Map<String, Sensor>  getSensors() { return sensors; }

    public List<SensorReading> getOrCreateReadings(String sensorId) {
        return readings.computeIfAbsent(sensorId, k -> new CopyOnWriteArrayList<>());
    }
}
