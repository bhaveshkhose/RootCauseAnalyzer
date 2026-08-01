package com.project.RootCauseAnalyzer.controller;

import tools.jackson.databind.ObjectMapper;
import com.project.RootCauseAnalyzer.model.*;
import com.project.RootCauseAnalyzer.repository.RcaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RcaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RcaRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanUp() {
        // Since it's a singleton in-memory repository, reset the topology
        repository.saveTopology(new DependencyGraph(new HashMap<>()));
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
        Map<String, List<String>> adjList = new HashMap<>();
        adjList.put("Gateway", List.of("ServiceA"));
        DependencyGraph graph = new DependencyGraph(adjList);

        mockMvc.perform(post("/api/topology")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(graph)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adjList.Gateway[0]", is("ServiceA")));
    }

    @Test
    void testEndToEndAnalysisWorkflow() throws Exception {
        // 1. Setup Topology
        Map<String, List<String>> adjList = new HashMap<>();
        adjList.put("Gateway", List.of("AuthService"));
        adjList.put("AuthService", Collections.emptyList());
        DependencyGraph graph = new DependencyGraph(adjList);
        repository.saveTopology(graph);

        // 2. Create Incident
        Incident incident = new Incident();
        incident.setTitle("Authentication failure");
        incident.setAffectedService("Gateway");

        String incidentJson = mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(incident)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.status", is("OPEN")))
                .andReturn().getResponse().getContentAsString();

        Incident createdIncident = objectMapper.readValue(incidentJson, Incident.class);
        String incidentId = createdIncident.getId();

        // 3. Upload Logs
        LogEntry gatewayLog = new LogEntry(null, incidentId, null, "ERROR", "Internal server error from AuthService", "Gateway");
        LogEntry authLog = new LogEntry(null, incidentId, null, "ERROR", "NullPointerException in user login logic", "AuthService");
        mockMvc.perform(post("/api/incidents/" + incidentId + "/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(gatewayLog, authLog))))
                .andExpect(status().isOk());

        // 4. Run Analysis
        mockMvc.perform(post("/api/incidents/" + incidentId + "/analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidentId", is(incidentId)))
                .andExpect(jsonPath("$.rootCauseService", is("AuthService")))
                .andExpect(jsonPath("$.confidenceScore", is(0.80)))
                .andExpect(jsonPath("$.contributingFactors[0]", containsString("NullPointerException")));
    }
}
