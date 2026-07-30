package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident , Long> {



}
