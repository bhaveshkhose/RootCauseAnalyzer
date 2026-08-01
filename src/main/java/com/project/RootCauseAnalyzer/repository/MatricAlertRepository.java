package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.entity.MatricAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatricAlertRepository extends JpaRepository<MatricAlert, Long> {
    List<MatricAlert> findByIncidentIncidentId(Long incidentId);
}
