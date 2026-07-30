package com.project.RootCauseAnalyzer;

import com.project.RootCauseAnalyzer.entity.Incident;
import com.project.RootCauseAnalyzer.enums.Incidentseverity;
import com.project.RootCauseAnalyzer.enums.Incidentstatus;
import com.project.RootCauseAnalyzer.repository.IncidentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.format.annotation.DateTimeFormat;

import java.sql.Time;
import java.time.LocalDateTime;
import java.time.LocalTime;

@SpringBootApplication
public class RootCauseAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(RootCauseAnalyzerApplication.class, args);
    }

}
