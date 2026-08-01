package com.project.RootCauseAnalyzer.controller;

import com.project.RootCauseAnalyzer.entity.*;
import com.project.RootCauseAnalyzer.enums.*;
import com.project.RootCauseAnalyzer.repository.RcaRepository;
import com.project.RootCauseAnalyzer.service.RcaEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class RcaController {

    private final RcaRepository repository;
    private final RcaEngine rcaEngine;

    public RcaController(RcaRepository repository, RcaEngine rcaEngine) {
        this.repository = repository;
        this.rcaEngine = rcaEngine;
    }

    // Incidents
    @PostMapping("/incidents")
    public ResponseEntity<Incident> createIncident(@RequestBody Incident incident) {
        if (incident.getStatus() == null) {
            incident.setStatus(Incidentstatus.Open);
        }
        if (incident.getSeverity() == null) {
            incident.setSeverity(Incidentseverity.medium);
        }
        if (incident.getDescription() == null || incident.getDescription().trim().isEmpty()) {
            incident.setDescription(incident.getTitle() != null ? incident.getTitle() : "No description provided");
        }
        Incident saved = repository.saveIncident(incident);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/incidents")
    public ResponseEntity<Collection<Incident>> getAllIncidents() {
        return ResponseEntity.ok(repository.findAllIncidents());
    }

    @GetMapping("/incidents/{id}")
    public ResponseEntity<Incident> getIncident(@PathVariable Long id) {
        return repository.findIncidentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Ingest Logs
    @PostMapping("/incidents/{id}/logs")
    public ResponseEntity<Void> ingestLogs(@PathVariable Long id, @RequestBody List<LogEntry> logs) {
        Incident incident = repository.findIncidentById(id).orElse(null);
        if (incident == null) {
            return ResponseEntity.notFound().build();
        }
        for (LogEntry log : logs) {
            log.setIncident(incident);
            repository.saveLog(log);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/incidents/{id}/logs")
    public ResponseEntity<List<LogEntry>> getLogs(@PathVariable Long id) {
        if (repository.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(repository.findLogsByIncidentId(id));
    }

    // Ingest Metrics
    @PostMapping("/incidents/{id}/metrics")
    public ResponseEntity<Void> ingestMetrics(@PathVariable Long id, @RequestBody List<MatricAlert> alerts) {
        Incident incident = repository.findIncidentById(id).orElse(null);
        if (incident == null) {
            return ResponseEntity.notFound().build();
        }
        for (MatricAlert alert : alerts) {
            alert.setIncident(incident);
            repository.saveMetricAlert(alert);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/incidents/{id}/metrics")
    public ResponseEntity<List<MatricAlert>> getMetrics(@PathVariable Long id) {
        if (repository.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(repository.findMetricsByIncidentId(id));
    }

    // Topology configuration
    @PostMapping("/topology")
    public ResponseEntity<Map<String, List<String>>> configureTopology(@RequestBody Map<String, List<String>> topology) {
        repository.saveTopologyMap(topology);
        return ResponseEntity.ok(repository.getTopologyMap());
    }

    @GetMapping("/topology")
    public ResponseEntity<Map<String, List<String>>> getTopology() {
        return ResponseEntity.ok(repository.getTopologyMap());
    }

    // Run Root Cause Analysis
    @PostMapping("/incidents/{id}/analyze")
    public ResponseEntity<AnalysisResult> runAnalysis(@PathVariable Long id) {
        try {
            AnalysisResult result = rcaEngine.analyze(id);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
