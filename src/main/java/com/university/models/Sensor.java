package com.university.models;

/**
 * Core POJO: Sensor
 * Represents a sensor deployed within a Room.
 * status values: "ACTIVE", "MAINTENANCE", "OFFLINE"
 */
public class Sensor {
    private String id;
    private String roomId;
    private String type;
    private String status;
    private Double currentValue;

    public Sensor() {}

    public Sensor(String id, String roomId, String type, String status, Double currentValue) {
        this.id           = id;
        this.roomId       = roomId;
        this.type         = type;
        this.status       = status;
        this.currentValue = currentValue;
    }

    public String getId()               { return id; }
    public void setId(String id)        { this.id = id; }

    public String getRoomId()           { return roomId; }
    public void setRoomId(String roomId){ this.roomId = roomId; }

    public String getType()             { return type; }
    public void setType(String type)    { this.type = type; }

    public String getStatus()               { return status; }
    public void setStatus(String status)    { this.status = status; }

    public Double getCurrentValue()                 { return currentValue; }
    public void setCurrentValue(Double currentValue){ this.currentValue = currentValue; }
}
