package com.project.RootCauseAnalyzer.service;

import com.project.RootCauseAnalyzer.model.*;
import com.project.RootCauseAnalyzer.repository.RcaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RcaEngineTest {

    private RcaRepository repository;
    private RcaEngine rcaEngine;

    @BeforeEach
    void setUp() {
        repository = new RcaRepository();
        rcaEngine = new RcaEngine(repository);

        // Setup service topology dependency graph:
        // API-Gateway -> Order-Service -> Payment-Database
        Map<String, List<String>> adjList = new HashMap<>();
        adjList.put("API-Gateway", List.of("Order-Service"));
        adjList.put("Order-Service", List.of("Payment-Database"));
        adjList.put("Payment-Database", Collections.emptyList());

        DependencyGraph topology = new DependencyGraph(adjList);
        repository.saveTopology(topology);
    }

    @Test
    void testAnalyze_RootCauseAtDatabase() {
        String incidentId = "inc-123";
        Incident incident = new Incident(
                incidentId,
                "API Gateway returning 500 errors",
                "OPEN",
                "HIGH",
                Instant.now(),
                "API-Gateway"
        );
        repository.saveIncident(incident);

        // Ingest telemetry
        // Gateway has timeout calling downstream
        repository.saveLog(new LogEntry("l1", incidentId, Instant.now(), "ERROR", "Timeout calling Order-Service", "API-Gateway"));
        // Order service has downstream database timeout
        repository.saveLog(new LogEntry("l2", incidentId, Instant.now(), "ERROR", "Connection refused from Database", "Order-Service"));
        // Database connection pool is maxed out
        repository.saveLog(new LogEntry("l3", incidentId, Instant.now(), "ERROR", "SQLTransientConnectionException - Connection pool exhausted", "Payment-Database"));
        repository.saveMetricAlert(new MetricAlert("m1", incidentId, "ActiveConnections", 100.0, 100.0, "Payment-Database", Instant.now()));

        // Run analysis
        AnalysisResult result = rcaEngine.analyze(incidentId);

        // Assertions
        assertNotNull(result);
        assertEquals(incidentId, result.getIncidentId());
        assertEquals("Payment-Database", result.getRootCauseService());
        assertTrue(result.getConfidenceScore() >= 0.90);
        assertTrue(result.getExplanation().contains("Payment-Database"));
        assertTrue(result.getRecommendedMitigation().contains("Database bottleneck suspected"));
        assertEquals(2, result.getContributingFactors().size());
    }

    @Test
    void testAnalyze_RootCauseLocalService() {
        String incidentId = "inc-456";
        Incident incident = new Incident(
                incidentId,
                "Gateway CPU Spike",
                "OPEN",
                "MEDIUM",
                Instant.now(),
                "API-Gateway"
        );
        repository.saveIncident(incident);

        // Ingest CPU alert on Gateway, downstream services are healthy
        repository.saveMetricAlert(new MetricAlert("m2", incidentId, "CPUPercentage", 95.0, 80.0, "API-Gateway", Instant.now()));

        // Run analysis
        AnalysisResult result = rcaEngine.analyze(incidentId);

        // Assertions
        assertNotNull(result);
        assertEquals("API-Gateway", result.getRootCauseService());
        assertTrue(result.getExplanation().contains("originated directly in the affected service"));
        assertTrue(result.getRecommendedMitigation().contains("Inspect internal logs"));
        assertEquals(1, result.getContributingFactors().size());
    }
}
