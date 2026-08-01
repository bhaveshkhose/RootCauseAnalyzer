package com.project.RootCauseAnalyzer.service;

import com.project.RootCauseAnalyzer.model.*;
import com.project.RootCauseAnalyzer.repository.RcaRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RcaEngine {

    private final RcaRepository repository;

    public RcaEngine(RcaRepository repository) {
        this.repository = repository;
    }

    public AnalysisResult analyze(String incidentId) {
        Incident incident = repository.findIncidentById(incidentId)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found: " + incidentId));

        List<LogEntry> logs = repository.findLogsByIncidentId(incidentId);
        List<MetricAlert> alerts = repository.findMetricsByIncidentId(incidentId);
        DependencyGraph graph = repository.getTopology();

        String affectedService = incident.getAffectedService();
        Set<String> visited = new HashSet<>();

        // Traversal to find the root cause service
        String rootCauseService = findDeepestFailure(affectedService, logs, alerts, graph, visited);

        // If no downstream failure was found, fallback to the affected service itself
        if (rootCauseService == null) {
            rootCauseService = affectedService;
        }

        // Collect contributing factors (logs and metric alerts) for the identified root cause service
        final String finalRootCause = rootCauseService;
        List<LogEntry> serviceLogs = logs.stream()
                .filter(l -> l.getServiceName().equalsIgnoreCase(finalRootCause) && "ERROR".equalsIgnoreCase(l.getLogLevel()))
                .collect(Collectors.toList());

        List<MetricAlert> serviceAlerts = alerts.stream()
                .filter(a -> a.getServiceName().equalsIgnoreCase(finalRootCause))
                .collect(Collectors.toList());

        List<String> contributingFactors = new ArrayList<>();
        for (LogEntry log : serviceLogs) {
            contributingFactors.add(String.format("Log [ERROR]: %s", log.getMessage()));
        }
        for (MetricAlert alert : serviceAlerts) {
            contributingFactors.add(String.format("Metric Alert: %s (Value: %.2f, Threshold: %.2f)",
                    alert.getMetricName(), alert.getValue(), alert.getThreshold()));
        }

        // Calculate confidence score
        double confidenceScore = 0.50; // default base confidence
        if (!serviceLogs.isEmpty() && !serviceAlerts.isEmpty()) {
            confidenceScore = 0.95;
        } else if (!serviceLogs.isEmpty()) {
            confidenceScore = 0.80;
        } else if (!serviceAlerts.isEmpty()) {
            confidenceScore = 0.75;
        }

        // Generate explanation and recommendation
        String explanation;
        String recommendedMitigation;

        if (finalRootCause.equalsIgnoreCase(affectedService)) {
            explanation = String.format("The incident originated directly in the affected service '%s' with no downstream failures detected.", affectedService);
            recommendedMitigation = "Inspect internal logs and heap dump of " + affectedService + " for local exceptions.";
        } else {
            explanation = String.format("Failure cascaded downstream from '%s' to '%s'. Deepest failing component is '%s'.",
                    affectedService, finalRootCause, finalRootCause);
            
            if (finalRootCause.toLowerCase().contains("database") || finalRootCause.toLowerCase().contains("db")) {
                recommendedMitigation = "Database bottleneck suspected. Check connection pool limits, deadlock alerts, or long-running database queries.";
            } else if (!serviceAlerts.isEmpty() && serviceAlerts.stream().anyMatch(a -> a.getMetricName().toLowerCase().contains("cpu"))) {
                recommendedMitigation = "High CPU usage detected on " + finalRootCause + ". Consider horizontal scaling or profiling cpu cycles.";
            } else {
                recommendedMitigation = "Investigate downstream service dependency health and network connectivity for " + finalRootCause;
            }
        }

        return new AnalysisResult(incidentId, finalRootCause, explanation, confidenceScore, contributingFactors, recommendedMitigation);
    }

    private String findDeepestFailure(String currentService, List<LogEntry> logs, List<MetricAlert> alerts, DependencyGraph graph, Set<String> visited) {
        if (currentService == null || visited.contains(currentService)) {
            return null;
        }
        visited.add(currentService);

        Map<String, List<String>> adjList = graph.getAdjList();
        List<String> downstream = adjList.get(currentService);

        if (downstream != null && !downstream.isEmpty()) {
            for (String dep : downstream) {
                if (isServiceFailing(dep, logs, alerts)) {
                    // Follow the path down to the downstream failure
                    String downstreamFailure = findDeepestFailure(dep, logs, alerts, graph, visited);
                    if (downstreamFailure != null) {
                        return downstreamFailure;
                    }
                    return dep;
                }
            }
        }

        // If no downstream dependencies are failing, check if the current service itself is failing
        if (isServiceFailing(currentService, logs, alerts)) {
            return currentService;
        }

        return null;
    }

    private boolean isServiceFailing(String serviceName, List<LogEntry> logs, List<MetricAlert> alerts) {
        boolean hasErrorLogs = logs.stream()
                .anyMatch(l -> l.getServiceName().equalsIgnoreCase(serviceName) && "ERROR".equalsIgnoreCase(l.getLogLevel()));
        boolean hasMetricAlerts = alerts.stream()
                .anyMatch(a -> a.getServiceName().equalsIgnoreCase(serviceName));
        return hasErrorLogs || hasMetricAlerts;
    }
}
