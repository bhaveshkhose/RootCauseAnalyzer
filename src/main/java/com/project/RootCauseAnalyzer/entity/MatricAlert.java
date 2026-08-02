package com.project.RootCauseAnalyzer.entity;


//String id, String incidentId, String metricName, double value, double threshold, String serviceName, Instant timestamp.

import com.project.RootCauseAnalyzer.enums.AlertSeverity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "matric_alert")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MatricAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long matricAlertId ;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Column(nullable = false)
    private String metricName ;

    @Column(nullable = false)
    private Double matricValue ;

    @Enumerated(EnumType.STRING)
    private AlertSeverity alertSeverity ;

    @Column(nullable = false)
    private Double threshold ;

    @Column(nullable = false , length = 100)
    private String serviceName ;

    @Column(nullable = false)
    private Instant timeStamp ;

    @PrePersist
    private void onCreate(){
        timeStamp = Instant.now();
    }
}
