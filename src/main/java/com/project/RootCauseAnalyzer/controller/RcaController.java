package com.project.RootCauseAnalyzer.controller;

import com.project.RootCauseAnalyzer.model.*;
import com.project.RootCauseAnalyzer.repository.RcaRepository;
import com.project.RootCauseAnalyzer.service.RcaEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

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
        if (incident.getId() == null || incident.getId().trim().isEmpty()) {
            incident.setId(UUID.randomUUID().toString());
        }
        if (incident.getCreatedAt() == null) {
            incident.setCreatedAt(Instant.now());
        }
        if (incident.getStatus() == null) {
            incident.setStatus("OPEN");
        }
        Incident saved = repository.saveIncident(incident);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/incidents")
    public ResponseEntity<Collection<Incident>> getAllIncidents() {
        return ResponseEntity.ok(repository.findAllIncidents());
    }

    @GetMapping("/incidents/{id}")
    public ResponseEntity<Incident> getIncident(@PathVariable String id) {
        return repository.findIncidentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Ingest Logs
    @PostMapping("/incidents/{id}/logs")
    public ResponseEntity<Void> ingestLogs(@PathVariable String id, @RequestBody List<LogEntry> logs) {
        if (repository.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        for (LogEntry log : logs) {
            log.setIncidentId(id);
            if (log.getId() == null) {
                log.setId(UUID.randomUUID().toString());
            }
            if (log.getTimestamp() == null) {
                log.setTimestamp(Instant.now());
            }
            repository.saveLog(log);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/incidents/{id}/logs")
    public ResponseEntity<List<LogEntry>> getLogs(@PathVariable String id) {
        if (repository.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(repository.findLogsByIncidentId(id));
    }

    // Ingest Metrics
    @PostMapping("/incidents/{id}/metrics")
    public ResponseEntity<Void> ingestMetrics(@PathVariable String id, @RequestBody List<MetricAlert> alerts) {
        if (repository.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        for (MetricAlert alert : alerts) {
            alert.setIncidentId(id);
            if (alert.getId() == null) {
                alert.setId(UUID.randomUUID().toString());
            }
            if (alert.getTimestamp() == null) {
                alert.setTimestamp(Instant.now());
            }
            repository.saveMetricAlert(alert);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/incidents/{id}/metrics")
    public ResponseEntity<List<MetricAlert>> getMetrics(@PathVariable String id) {
        if (repository.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(repository.findMetricsByIncidentId(id));
    }

    // Topology configuration
    @PostMapping("/topology")
    public ResponseEntity<DependencyGraph> configureTopology(@RequestBody DependencyGraph topology) {
        repository.saveTopology(topology);
        return ResponseEntity.ok(repository.getTopology());
    }

    @GetMapping("/topology")
    public ResponseEntity<DependencyGraph> getTopology() {
        return ResponseEntity.ok(repository.getTopology());
    }

    // Run Root Cause Analysis
    @PostMapping("/incidents/{id}/analyze")
    public ResponseEntity<AnalysisResult> runAnalysis(@PathVariable String id) {
        try {
            AnalysisResult result = rcaEngine.analyze(id);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
