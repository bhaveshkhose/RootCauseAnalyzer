package com.project.RootCauseAnalyzer.model;

import java.time.Instant;

public class LogEntry {
    private String id;
    private String incidentId;
    private Instant timestamp;
    private String logLevel; // e.g., ERROR, WARN, INFO
    private String message;
    private String serviceName;

    // Constructors
    public LogEntry() {}

    public LogEntry(String id, String incidentId, Instant timestamp, String logLevel, String message, String serviceName) {
        this.id = id;
        this.incidentId = incidentId;
        this.timestamp = timestamp;
        this.logLevel = logLevel;
        this.message = message;
        this.serviceName = serviceName;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public String getLogLevel() { return logLevel; }
    public void setLogLevel(String logLevel) { this.logLevel = logLevel; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
}
