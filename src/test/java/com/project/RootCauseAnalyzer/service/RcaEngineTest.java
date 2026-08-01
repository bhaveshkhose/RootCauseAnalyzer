package com.project.RootCauseAnalyzer.service;

import com.project.RootCauseAnalyzer.entity.*;
import com.project.RootCauseAnalyzer.enums.*;
import com.project.RootCauseAnalyzer.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RcaEngineTest {

    @Autowired
    private RcaRepository repository;

    @Autowired
    private RcaEngine rcaEngine;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private LogEntryRepository logEntryRepository;

    @Autowired
    private MatricAlertRepository matricAlertRepository;

    @Autowired
    private ServiceNodeRepository serviceNodeRepository;

    @BeforeEach
    void setUp() {
        logEntryRepository.deleteAll();
        matricAlertRepository.deleteAll();
        incidentRepository.deleteAll();
        serviceNodeRepository.deleteAll();

        // Setup service topology dependency graph:
        // API-Gateway -> Order-Service -> Payment-Database
        Map<String, List<String>> topology = new HashMap<>();
        topology.put("API-Gateway", List.of("Order-Service"));
        topology.put("Order-Service", List.of("Payment-Database"));
        topology.put("Payment-Database", Collections.emptyList());

        repository.saveTopologyMap(topology);
    }

    @Test
    void testAnalyze_RootCauseAtDatabase() {
        Incident incident = new Incident();
        incident.setTitle("API Gateway returning 500 errors");
        incident.setDescription("API Gateway returning 500 errors");
        incident.setStatus(Incidentstatus.Open);
        incident.setSeverity(Incidentseverity.high);
        incident.setAffectedService("API-Gateway");

        Incident savedIncident = repository.saveIncident(incident);
        Long incidentId = savedIncident.getIncidentId();

        // Ingest telemetry
        LogEntry log1 = new LogEntry();
        log1.setIncident(savedIncident);
        log1.setLogLevel(loglevel.Error);
        log1.setMessage("Timeout calling Order-Service");
        log1.setServiceName("API-Gateway");
        repository.saveLog(log1);

        LogEntry log2 = new LogEntry();
        log2.setIncident(savedIncident);
        log2.setLogLevel(loglevel.Error);
        log2.setMessage("Connection refused from Database");
        log2.setServiceName("Order-Service");
        repository.saveLog(log2);

        LogEntry log3 = new LogEntry();
        log3.setIncident(savedIncident);
        log3.setLogLevel(loglevel.Error);
        log3.setMessage("SQLTransientConnectionException - Connection pool exhausted");
        log3.setServiceName("Payment-Database");
        repository.saveLog(log3);

        MatricAlert alert = new MatricAlert();
        alert.setIncident(savedIncident);
        alert.setMetricName("ActiveConnections");
        alert.setMatricValue(100.0);
        alert.setThreshold(100.0);
        alert.setServiceName("Payment-Database");
        alert.setTimeStamp(Instant.now());
        alert.setAlertSeverity(AlertSeverity.CRITICAL);
        repository.saveMetricAlert(alert);

        // Run analysis
        AnalysisResult result = rcaEngine.analyze(incidentId);

        // Assertions
        assertNotNull(result);
        assertEquals(incidentId, result.getIncident().getIncidentId());
        assertEquals("Payment-Database", result.getRootCauseService());
        assertTrue(result.getConfidenceScore() >= 0.90);
        assertTrue(result.getExplanation().contains("Payment-Database"));
        assertTrue(result.getRecommendedMitigation().contains("Database bottleneck suspected"));
    }

    @Test
    void testAnalyze_RootCauseLocalService() {
        Incident incident = new Incident();
        incident.setTitle("Gateway CPU Spike");
        incident.setDescription("Gateway CPU Spike");
        incident.setStatus(Incidentstatus.Open);
        incident.setSeverity(Incidentseverity.medium);
        incident.setAffectedService("API-Gateway");

        Incident savedIncident = repository.saveIncident(incident);
        Long incidentId = savedIncident.getIncidentId();

        // Ingest CPU alert on Gateway, downstream services are healthy
        MatricAlert alert = new MatricAlert();
        alert.setIncident(savedIncident);
        alert.setMetricName("CPUPercentage");
        alert.setMatricValue(95.0);
        alert.setThreshold(80.0);
        alert.setServiceName("API-Gateway");
        alert.setTimeStamp(Instant.now());
        alert.setAlertSeverity(AlertSeverity.HIGH);
        repository.saveMetricAlert(alert);

        // Run analysis
        AnalysisResult result = rcaEngine.analyze(incidentId);

        // Assertions
        assertNotNull(result);
        assertEquals("API-Gateway", result.getRootCauseService());
        assertTrue(result.getExplanation().contains("originated directly in the affected service"));
        assertTrue(result.getRecommendedMitigation().contains("Inspect internal logs"));
    }
}
