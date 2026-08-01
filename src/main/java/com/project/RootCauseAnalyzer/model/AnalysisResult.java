package com.project.RootCauseAnalyzer.model;

import java.util.List;

public class AnalysisResult {
    private String incidentId;
    private String rootCauseService;
    private String explanation;
    private double confidenceScore;
    private List<String> contributingFactors;
    private String recommendedMitigation;

    // Constructors
    public AnalysisResult() {}

    public AnalysisResult(String incidentId, String rootCauseService, String explanation, double confidenceScore, List<String> contributingFactors, String recommendedMitigation) {
        this.incidentId = incidentId;
        this.rootCauseService = rootCauseService;
        this.explanation = explanation;
        this.confidenceScore = confidenceScore;
        this.contributingFactors = contributingFactors;
        this.recommendedMitigation = recommendedMitigation;
    }

    // Getters and Setters
    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }

    public String getRootCauseService() { return rootCauseService; }
    public void setRootCauseService(String rootCauseService) { this.rootCauseService = rootCauseService; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public List<String> getContributingFactors() { return contributingFactors; }
    public void setContributingFactors(List<String> contributingFactors) { this.contributingFactors = contributingFactors; }

    public String getRecommendedMitigation() { return recommendedMitigation; }
    public void setRecommendedMitigation(String recommendedMitigation) { this.recommendedMitigation = recommendedMitigation; }
}
