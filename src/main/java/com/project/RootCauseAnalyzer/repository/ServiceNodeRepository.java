package com.project.RootCauseAnalyzer.repository;

import com.project.RootCauseAnalyzer.entity.ServiceNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceNodeRepository extends JpaRepository<ServiceNode, String> {
}
