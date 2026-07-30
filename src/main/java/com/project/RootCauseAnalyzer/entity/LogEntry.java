package com.project.RootCauseAnalyzer.entity;


import com.project.RootCauseAnalyzer.enums.loglevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Entity
@Table(name = "logEntry")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;

    @ManyToOne
    @JoinColumn(name = "incident_id")
    private Incident incident ;

    @Enumerated(EnumType.STRING)
    private loglevel logLevel ;

    @Column(nullable = false  , length = 255)
    private String message ;

    @Column(nullable = false )
    private String serviceName ;

    private LocalDateTime timestamp ;

    @PrePersist
    public void onCreated(){
        timestamp = LocalDateTime.now();
    }

}
