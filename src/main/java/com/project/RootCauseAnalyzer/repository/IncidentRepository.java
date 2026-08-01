package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {
}
