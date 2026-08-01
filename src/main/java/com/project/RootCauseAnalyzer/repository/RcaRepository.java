package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.model.*;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RcaRepository {
    private final Map<String, Incident> incidents = new ConcurrentHashMap<>();
    private final Map<String, List<LogEntry>> logsByIncident = new ConcurrentHashMap<>();
    private final Map<String, List<MetricAlert>> metricsByIncident = new ConcurrentHashMap<>();
    private DependencyGraph dependencyGraph = new DependencyGraph(new ConcurrentHashMap<>());

    // Incidents
    public Incident saveIncident(Incident incident) {
        incidents.put(incident.getId(), incident);
        return incident;
    }

    public Optional<Incident> findIncidentById(String id) {
        return Optional.ofNullable(incidents.get(id));
    }

    public Collection<Incident> findAllIncidents() {
        return incidents.values();
    }

    // Logs
    public void saveLog(LogEntry log) {
        logsByIncident.computeIfAbsent(log.getIncidentId(), k -> Collections.synchronizedList(new ArrayList<>()))
                .add(log);
    }

    public List<LogEntry> findLogsByIncidentId(String incidentId) {
        return logsByIncident.getOrDefault(incidentId, Collections.emptyList());
    }

    // Metrics
    public void saveMetricAlert(MetricAlert alert) {
        metricsByIncident.computeIfAbsent(alert.getIncidentId(), k -> Collections.synchronizedList(new ArrayList<>()))
                .add(alert);
    }

    public List<MetricAlert> findMetricsByIncidentId(String incidentId) {
        return metricsByIncident.getOrDefault(incidentId, Collections.emptyList());
    }

    // Dependency Graph (Topology)
    public void saveTopology(DependencyGraph graph) {
        this.dependencyGraph = graph;
    }

    public DependencyGraph getTopology() {
        return this.dependencyGraph;
    }
}
