package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.entity.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogEntryRepository extends JpaRepository<LogEntry , Long> {

}
