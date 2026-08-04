package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.entity.Incident;
import com.project.RootCauseAnalyzer.enums.Incidentseverity;
import com.project.RootCauseAnalyzer.enums.Incidentstatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByStatus(Incidentstatus status);

    List<Incident> findBySeverity(Incidentseverity severity);

    List<Incident> findByAffectedServiceContainingIgnoreCase(String serviceName);

    List<Incident> findByStatusAndSeverity(Incidentstatus status, Incidentseverity severity);

    List<Incident> findByTitleContainingIgnoreCase(String title);
}
