package com.project.RootCauseAnalyzer.entity;


import com.project.RootCauseAnalyzer.enums.Incidentseverity;
import com.project.RootCauseAnalyzer.enums.Incidentstatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.apachecommons.CommonsLog;

import java.time.LocalDateTime;

@Entity
@Table(name = "incidents")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long incidentId ;

    @Column(nullable = false , length = 150)
    private String title ;

    @Column(nullable = false , length = 1000)
    private String description ;

    @Enumerated(EnumType.STRING)
    private Incidentstatus status ;

    @Enumerated(EnumType.STRING)
    private Incidentseverity severity ;


    private LocalDateTime createdAt ;

    @Column(nullable = false , length = 200)
    private String affectedService ;

    @PrePersist
    public void onCreate(){
        createdAt = LocalDateTime.now();
    }


}
