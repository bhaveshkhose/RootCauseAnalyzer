package com.project.RootCauseAnalyzer.controller;

import com.project.RootCauseAnalyzer.service.RcaService;
import tools.jackson.databind.ObjectMapper;
import com.project.RootCauseAnalyzer.entity.*;
import com.project.RootCauseAnalyzer.enums.*;
import com.project.RootCauseAnalyzer.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RcaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RcaService repository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private LogEntryRepository logEntryRepository;

    @Autowired
    private MatricAlertRepository matricAlertRepository;

    @Autowired
    private ServiceNodeRepository serviceNodeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanUp() {
        logEntryRepository.deleteAll();
        matricAlertRepository.deleteAll();
        incidentRepository.deleteAll();
        serviceNodeRepository.deleteAll();
    }

    @Test
    void testGetSystemPlan() throws Exception {
        mockMvc.perform(get("/api/plan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectName", is("Root Cause Analyzer Backend")))
                .andExpect(jsonPath("$.architectureType", is("Monolithic Spring Boot Application")))
                .andExpect(jsonPath("$.endpoints", hasKey("POST /api/incidents")))
                .andExpect(jsonPath("$.roadmap", hasKey("Phase 1 - In-Memory Core (Current)")));
    }

    @Test
    void testTopologyConfiguration() throws Exception {
        Map<String, List<String>> topology = new HashMap<>();
        topology.put("Gateway", List.of("ServiceA"));

        mockMvc.perform(post("/api/topology")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(topology)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Gateway[0]", is("ServiceA")));
    }

    @Test
    void testEndToEndAnalysisWorkflow() throws Exception {
        // 1. Setup Topology
        Map<String, List<String>> topology = new HashMap<>();
        topology.put("Gateway", List.of("AuthService"));
        topology.put("AuthService", Collections.emptyList());
        repository.saveTopologyMap(topology);

        // 2. Create Incident Entity
        Incident incident = new Incident();
        incident.setTitle("Authentication failure");
        incident.setAffectedService("Gateway");
        incident.setDescription("Auth system is degraded");

        String incidentJson = mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(incident)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidentId", notNullValue()))
                .andExpect(jsonPath("$.status", is("Open")))
                .andReturn().getResponse().getContentAsString();

        Incident createdIncident = objectMapper.readValue(incidentJson, Incident.class);
        Long incidentId = createdIncident.getIncidentId();

        // 3. Upload Logs
        LogEntry gatewayLog = new LogEntry();
        gatewayLog.setServiceName("Gateway");
        gatewayLog.setLogLevel(loglevel.Error);
        gatewayLog.setMessage("Internal server error from AuthService");

        LogEntry authLog = new LogEntry();
        authLog.setServiceName("AuthService");
        authLog.setLogLevel(loglevel.Error);
        authLog.setMessage("NullPointerException in user login logic");

        mockMvc.perform(post("/api/incidents/" + incidentId + "/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(gatewayLog, authLog))))
                .andExpect(status().isOk());

        // 4. Run Analysis
        mockMvc.perform(post("/api/incidents/" + incidentId + "/analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incident.incidentId", is(incidentId.intValue())))
                .andExpect(jsonPath("$.rootCauseService", is("AuthService")))
                .andExpect(jsonPath("$.confidenceScore", is(0.80)))
                .andExpect(jsonPath("$.explanation", containsString("AuthService")));
    }

    @Test
    void testMetricsIngestion() throws Exception {
        Incident incident = new Incident();
        incident.setTitle("Metric test incident");
        incident.setAffectedService("Gateway");
        incident.setDescription("Testing metric alert endpoint");

        String incidentJson = mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(incident)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Incident createdIncident = objectMapper.readValue(incidentJson, Incident.class);
        Long incidentId = createdIncident.getIncidentId();

        String metricsJson = "[\n" +
                "  {\n" +
                "    \"metricName\": \"ActiveConnections\",\n" +
                "    \"matricValue\": 100.0,\n" +
                "    \"threshold\": 80.0,\n" +
                "    \"serviceName\": \"Payment-Database\"\n" +
                "  }\n" +
                "]";

        mockMvc.perform(post("/api/incidents/" + incidentId + "/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(metricsJson))
                .andExpect(status().isOk());
    }
}
