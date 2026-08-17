package com.project.RootCauseAnalyzer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class PlanController {

    @GetMapping("/plans")
    public ResponseEntity<Map<String, Object>> getSystemPlan() {
        Map<String, Object> plan = new LinkedHashMap<>();

        plan.put("projectName", "Root Cause Analyzer Backend");
        plan.put("version", "1.0.0");
        plan.put("architectureType", "Monolithic Spring Boot Application");
        plan.put("description", "A lightweight, graph-traversal based Root Cause Analysis engine that ingests system incidents, error logs, and metric alerts to diagnose cascading failures.");

        // Architecture Component mapping
        Map<String, Object> components = new  LinkedHashMap<>();
        components.put("models", List.of("Incident", "LogEntry", "MetricAlert", "DependencyGraph", "AnalysisResult"));
        components.put("dataStore", "In-memory RcaRepository (ConcurrentHashMap based, ready for JPA migration)");
        components.put("analysisEngine", "RcaEngine - walks dependency topology downstream from the affected service to find leaf failures");
        plan.put("components", components);

        // API Endpoints Catalog
        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("POST /api/incidents", "Register a system degradation incident");
        endpoints.put("GET /api/incidents", "List all registered incidents");
        endpoints.put("POST /api/incidents/{id}/logs", "Ingest log entries for correlation");
        endpoints.put("POST /api/incidents/{id}/metrics", "Ingest telemetry metrics/alerts");
        endpoints.put("POST /api/topology", "Update service dependency topology");
        endpoints.put("POST /api/incidents/{id}/analyze", "Trigger downstream graph traversal root cause analysis");
        endpoints.put("GET /api/plan", "Returns this architecture design and roadmap description");
        plan.put("endpoints", endpoints);

        // Future Extension Roadmap
        Map<String, Object> roadmap = new LinkedHashMap<>();
        roadmap.put("Phase 1 - In-Memory Core (Current)", "Completed core graph traversal engine, model schemas, and memory repositories.");
        roadmap.put("Phase 2 - Persistent DB", "Add Spring Data JPA, H2 database profiles for development, and Postgres for production storage.");
        roadmap.put("Phase 3 - Agentic AI Analyzer", "Integrate LangChain4j or raw Gemini SDK to provide natural language failure summaries based on the correlated logs/metrics.");
        roadmap.put("Phase 4 - Visualization Frontend", "Build a dashboard (React/Vite) displaying interactive service topology graphs and annotated root cause timelines.");
        plan.put("roadmap", roadmap);

        return ResponseEntity.ok(plan);
    }
}
