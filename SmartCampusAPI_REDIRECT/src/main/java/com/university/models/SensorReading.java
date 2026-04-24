package com.university.models;

/**
 * Core POJO: SensorReading
 * Represents a single historical reading captured by a Sensor.
 */
public class SensorReading {
    private String id;
    private String sensorId;
    private Double value;
    private Long timestamp;

    public SensorReading() {}

    public SensorReading(String id, String sensorId, Double value, Long timestamp) {
        this.id        = id;
        this.sensorId  = sensorId;
        this.value     = value;
        this.timestamp = timestamp;
    }

    public String getId()                   { return id; }
    public void setId(String id)            { this.id = id; }

    public String getSensorId()             { return sensorId; }
    public void setSensorId(String sensorId){ this.sensorId = sensorId; }

    public Double getValue()                { return value; }
    public void setValue(Double value)      { this.value = value; }

    public Long getTimestamp()              { return timestamp; }
    public void setTimestamp(Long timestamp){ this.timestamp = timestamp; }
}
