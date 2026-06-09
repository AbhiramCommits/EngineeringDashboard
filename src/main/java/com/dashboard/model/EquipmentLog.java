package com.dashboard.model;

import java.time.LocalDateTime;

public class EquipmentLog {

    private int id;
    private String deviceId;
    private String eventType;
    private String description;
    private String severity;
    private LocalDateTime timestamp;

    public EquipmentLog() {
    }

    public EquipmentLog(int id, String deviceId, String eventType, String description, String severity, LocalDateTime timestamp) {
        this.id = id;
        this.deviceId = deviceId;
        this.eventType = eventType;
        this.description = description;
        this.severity = severity;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
