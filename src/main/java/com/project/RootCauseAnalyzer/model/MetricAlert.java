package com.project.RootCauseAnalyzer.model;

import java.time.Instant;

public class MetricAlert {
    private String id;
    private String incidentId;
    private String metricName;
    private double value;
    private double threshold;
    private String serviceName;
    private Instant timestamp;

    // Constructors
    public MetricAlert() {}

    public MetricAlert(String id, String incidentId, String metricName, double value, double threshold, String serviceName, Instant timestamp) {
        this.id = id;
        this.incidentId = incidentId;
        this.metricName = metricName;
        this.value = value;
        this.threshold = threshold;
        this.serviceName = serviceName;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }

    public String getMetricName() { return metricName; }
    public void setMetricName(String metricName) { this.metricName = metricName; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public double getThreshold() { return threshold; }
    public void setThreshold(double threshold) { this.threshold = threshold; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
