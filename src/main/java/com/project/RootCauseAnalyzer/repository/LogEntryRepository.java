package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.entity.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {
    List<LogEntry> findByIncidentIncidentId(Long incidentId);
}
