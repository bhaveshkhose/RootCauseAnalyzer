package com.project.RootCauseAnalyzer.controller;

import com.project.RootCauseAnalyzer.Dto.AnalysisResultResponse;
import com.project.RootCauseAnalyzer.entity.*;
import com.project.RootCauseAnalyzer.enums.*;
import com.project.RootCauseAnalyzer.repository.AnalysisResultRepository;
import com.project.RootCauseAnalyzer.service.RcaService;
import com.project.RootCauseAnalyzer.service.RcaEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class RcaController {

    private final RcaService rcaService;
    private final RcaEngine rcaEngine;

    public RcaController(RcaService repository, RcaEngine rcaEngine) {
        this.rcaService = repository;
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
        Incident saved = rcaService.saveIncident(incident);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/incidents")
    public ResponseEntity<Collection<Incident>> getAllIncidents(
            @RequestParam(required = false) Incidentstatus status,
            @RequestParam(required = false) Incidentseverity severity,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String title) {
        
        if (status != null && severity != null) {
            return ResponseEntity.ok(rcaService.findIncidentsByStatusAndSeverity(status, severity));
        } else if (status != null) {
            return ResponseEntity.ok(rcaService.findIncidentsByStatus(status));
        } else if (severity != null) {
            return ResponseEntity.ok(rcaService.findIncidentsBySeverity(severity));
        } else if (service != null && !service.isEmpty()) {
            return ResponseEntity.ok(rcaService.findIncidentsByService(service));
        } else if (title != null && !title.isEmpty()) {
            return ResponseEntity.ok(rcaService.findIncidentsByTitle(title));
        }
        
        return ResponseEntity.ok(rcaService.findAllIncidents());
    }

    @GetMapping("/incidents/{id}")
    public ResponseEntity<Incident> getIncident(@PathVariable Long id) {
        return rcaService.findIncidentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Ingest Logs
    @PostMapping("/incidents/{id}/logs")
    public ResponseEntity<String> ingestLogs(@PathVariable Long id, @RequestBody List<LogEntry> logs) {
        Incident incident = rcaService.findIncidentById(id).orElse(null);
        if (incident == null) {
            return ResponseEntity.notFound().build();
        }
        for (LogEntry log : logs) {
            log.setIncident(incident);
            rcaService.saveLog(log);
        }
        return ResponseEntity.ok().body("Logs Are Created Successfully");
    }

    @GetMapping("/incidents/{id}/logs")
    public ResponseEntity<List<LogEntry>> getLogs(@PathVariable Long id) {
        if (rcaService.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rcaService.findLogsByIncidentId(id));
    }

    // Ingest Metrics
    @PostMapping("/incidents/{id}/metrics")
    public ResponseEntity<String> ingestMetrics(@PathVariable Long id, @RequestBody List<MatricAlert> alerts) {
        Incident incident = rcaService.findIncidentById(id).orElse(null);
        if (incident == null) {
            return ResponseEntity.notFound().build();
        }
        for (MatricAlert alert : alerts) {
            alert.setIncident(incident);
            rcaService.saveMetricAlert(alert);
        }
        return ResponseEntity.ok().body("Metrics are created Successfully");
    }

    @GetMapping("/incidents/{id}/metrics")
    public ResponseEntity<List<MatricAlert>> getMetrics(@PathVariable Long id) {
        if (rcaService.findIncidentById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rcaService.findMetricsByIncidentId(id));
    }

    // Topology configuration
    @PostMapping("/topology")
    public ResponseEntity<Map<String, List<String>>> configureTopology(@RequestBody Map<String, List<String>> topology) {
        rcaService.saveTopologyMap(topology);
        return ResponseEntity.ok(rcaService.getTopologyMap());
    }

    @GetMapping("/topology")
    public ResponseEntity<Map<String, List<String>>> getTopology() {
        return ResponseEntity.ok(rcaService.getTopologyMap());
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

    @GetMapping("/incidents/{id}/rootCause")
    public ResponseEntity<AnalysisResultResponse> getRootCause(@PathVariable Long id){

        AnalysisResultResponse analysisResultResponse = rcaService.findAnalysisResultById(id);
        return ResponseEntity.ok(analysisResultResponse) ;

    }
}
