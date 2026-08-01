package com.project.RootCauseAnalyzer.model;

import java.time.Instant;

public class Incident {
    private String id;
    private String title;
    private String status; // e.g., OPEN, RESOLVED
    private String severity; // e.g., HIGH, MEDIUM, LOW
    private Instant createdAt;
    private String affectedService;

    // Constructors
    public Incident() {}

    public Incident(String id, String title, String status, String severity, Instant createdAt, String affectedService) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.severity = severity;
        this.createdAt = createdAt;
        this.affectedService = affectedService;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public String getAffectedService() { return affectedService; }
    public void setAffectedService(String affectedService) { this.affectedService = affectedService; }
}
