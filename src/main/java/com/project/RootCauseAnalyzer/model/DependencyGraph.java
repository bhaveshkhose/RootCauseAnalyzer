package com.project.RootCauseAnalyzer.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DependencyGraph {
    private Map<String, List<String>> adjList = new HashMap<>();

    // Constructors
    public DependencyGraph() {}

    public DependencyGraph(Map<String, List<String>> adjList) {
        this.adjList = adjList;
    }

    // Getters and Setters
    public Map<String, List<String>> getAdjList() { return adjList; }
    public void setAdjList(Map<String, List<String>> adjList) { this.adjList = adjList; }
}
