package com.project.RootCauseAnalyzer.entity;


//String incidentId, String rootCauseService, String explanation,
// double confidenceScore, List<String> contributingFactors (critical logs/metrics),
// String recommendedMitigation.

import jakarta.persistence.*;

@Entity
@Table(name="analysis_result")
public class AnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="incident_id")
    private Incident incident;

    private String rootCauseService;

    @Column(length=3000)
    private String explanation;

    private Double confidenceScore;

    @Column(length=2000)
    private String recommendedMitigation;

}