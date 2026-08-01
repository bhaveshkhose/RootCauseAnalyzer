package com.project.RootCauseAnalyzer.service;

import com.project.RootCauseAnalyzer.entity.*;
import com.project.RootCauseAnalyzer.enums.loglevel;
import com.project.RootCauseAnalyzer.repository.AnalysisResultRepository;
import com.project.RootCauseAnalyzer.repository.RcaRepository;
import com.project.RootCauseAnalyzer.repository.ServiceNodeRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RcaEngine {

    private final RcaRepository repository;
    private final AnalysisResultRepository analysisResultRepository;
    private final ServiceNodeRepository serviceNodeRepository;

    public RcaEngine(RcaRepository repository,
                     AnalysisResultRepository analysisResultRepository,
                     ServiceNodeRepository serviceNodeRepository) {
        this.repository = repository;
        this.analysisResultRepository = analysisResultRepository;
        this.serviceNodeRepository = serviceNodeRepository;
    }

    public AnalysisResult analyze(Long incidentId) {
        Incident incident = repository.findIncidentById(incidentId)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found: " + incidentId));

        List<LogEntry> logs = repository.findLogsByIncidentId(incidentId);
        List<MatricAlert> alerts = repository.findMetricsByIncidentId(incidentId);

        String affectedService = incident.getAffectedService();
        Set<String> visited = new HashSet<>();

        // Traversal to find the root cause service
        String rootCauseService = findDeepestFailure(affectedService, logs, alerts, visited);

        // If no downstream failure was found, fallback to the affected service itself
        if (rootCauseService == null) {
            rootCauseService = affectedService;
        }

        // Collect contributing factors (logs and metric alerts) for the identified root cause service
        final String finalRootCause = rootCauseService;
        List<LogEntry> serviceLogs = logs.stream()
                .filter(l -> l.getServiceName().equalsIgnoreCase(finalRootCause) && loglevel.Error == l.getLogLevel())
                .collect(Collectors.toList());

        List<MatricAlert> serviceAlerts = alerts.stream()
                .filter(a -> a.getServiceName().equalsIgnoreCase(finalRootCause))
                .collect(Collectors.toList());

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

        // Persist the entity in the database
        AnalysisResult dbResult = new AnalysisResult();
        dbResult.setIncident(incident);
        dbResult.setRootCauseService(finalRootCause);
        dbResult.setExplanation(explanation);
        dbResult.setConfidenceScore(confidenceScore);
        dbResult.setRecommendedMitigation(recommendedMitigation);
        
        return analysisResultRepository.save(dbResult);
    }

    private String findDeepestFailure(String currentService, List<LogEntry> logs, List<MatricAlert> alerts, Set<String> visited) {
        if (currentService == null || visited.contains(currentService)) {
            return null;
        }
        visited.add(currentService);

        // Fetch the node from the database to see its registered downstream dependencies
        ServiceNode node = serviceNodeRepository.findById(currentService).orElse(null);
        if (node != null && node.getDependencies() != null) {
            for (ServiceNode dep : node.getDependencies()) {
                String depName = dep.getServiceName();
                if (isServiceFailing(depName, logs, alerts)) {
                    // Follow the path down to the downstream failure
                    String downstreamFailure = findDeepestFailure(depName, logs, alerts, visited);
                    if (downstreamFailure != null) {
                        return downstreamFailure;
                    }
                    return depName;
                }
            }
        }

        // If no downstream dependencies are failing, check if the current service itself is failing
        if (isServiceFailing(currentService, logs, alerts)) {
            return currentService;
        }

        return null;
    }

    private boolean isServiceFailing(String serviceName, List<LogEntry> logs, List<MatricAlert> alerts) {
        boolean hasErrorLogs = logs.stream()
                .anyMatch(l -> l.getServiceName().equalsIgnoreCase(serviceName) && loglevel.Error == l.getLogLevel());
        boolean hasMetricAlerts = alerts.stream()
                .anyMatch(a -> a.getServiceName().equalsIgnoreCase(serviceName));
        return hasErrorLogs || hasMetricAlerts;
    }
}
