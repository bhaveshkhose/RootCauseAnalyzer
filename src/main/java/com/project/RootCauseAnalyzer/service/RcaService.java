package com.project.RootCauseAnalyzer.service;

import com.project.RootCauseAnalyzer.Dto.AnalysisResultResponse;
import com.project.RootCauseAnalyzer.entity.*;
import com.project.RootCauseAnalyzer.enums.Incidentseverity;
import com.project.RootCauseAnalyzer.enums.Incidentstatus;
import com.project.RootCauseAnalyzer.repository.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Repository
public class RcaService {

    private final IncidentRepository incidentRepository;
    private final LogEntryRepository logEntryRepository;
    private final MatricAlertRepository matricAlertRepository;
    private final ServiceNodeRepository serviceNodeRepository;
    private final AnalysisResultRepository analysisResultRepository;

    public RcaService(IncidentRepository incidentRepository,
                      LogEntryRepository logEntryRepository,
                      MatricAlertRepository matricAlertRepository,
                      ServiceNodeRepository serviceNodeRepository,
                      AnalysisResultRepository analysisResultRepository) {
        this.incidentRepository = incidentRepository;
        this.logEntryRepository = logEntryRepository;
        this.matricAlertRepository = matricAlertRepository;
        this.serviceNodeRepository = serviceNodeRepository;
        this.analysisResultRepository = analysisResultRepository;
    }

    // Incidents
    public Incident saveIncident(Incident incident) {
        return incidentRepository.save(incident);
    }

    public Optional<Incident> findIncidentById(Long id) {
        return incidentRepository.findById(id);
    }

    public Collection<Incident> findAllIncidents() {
        return incidentRepository.findAll();
    }

    public List<Incident> findIncidentsByStatus(Incidentstatus status) {
        return incidentRepository.findByStatus(status);
    }

    public List<Incident> findIncidentsBySeverity(Incidentseverity severity) {
        return incidentRepository.findBySeverity(severity);
    }

    public List<Incident> findIncidentsByService(String serviceName) {
        return incidentRepository.findByAffectedServiceContainingIgnoreCase(serviceName);
    }

    public List<Incident> findIncidentsByStatusAndSeverity(Incidentstatus status, Incidentseverity severity) {
        return incidentRepository.findByStatusAndSeverity(status, severity);
    }

    public List<Incident> findIncidentsByTitle(String title) {
        return incidentRepository.findByTitleContainingIgnoreCase(title);
    }

    // Logs
    public void saveLog(LogEntry log) {
        logEntryRepository.save(log);
    }

    public List<LogEntry> findLogsByIncidentId(Long incidentId) {
        return logEntryRepository.findByIncidentIncidentId(incidentId);
    }

    // Metrics / MatricAlerts
    public void saveMetricAlert(MatricAlert alert) {
        matricAlertRepository.save(alert);
    }

    public List<MatricAlert> findMetricsByIncidentId(Long incidentId) {
        return matricAlertRepository.findByIncidentIncidentId(incidentId);
    }

    public AnalysisResultResponse findAnalysisResultById(Long analysisId){
         Optional<AnalysisResult> analysisResult = analysisResultRepository.findByIncidentIncidentId(analysisId);

         return new AnalysisResultResponse(analysisResult.get().getRootCauseService());
    }

    // Service Dependency Graph Topology Map
    @Transactional
    public void  saveTopologyMap(Map<String, List<String>> topology) {
        // Clear all dependencies first
        List<ServiceNode> existingNodes = serviceNodeRepository.findAll();
        for (ServiceNode node : existingNodes) {
            node.getDependencies().clear();
            serviceNodeRepository.save(node);
        }
        
        // Clear all nodes
        serviceNodeRepository.deleteAll();

        // 1. Create and save all nodes first to avoid TransientObjectException
        Set<String> allServiceNames = new HashSet<>();
        for (Map.Entry<String, List<String>> entry : topology.entrySet()) {
            if (entry.getKey() != null) allServiceNames.add(entry.getKey());
            if (entry.getValue() != null) {
                allServiceNames.addAll(entry.getValue());
            }
        }

        Map<String, ServiceNode> nodeMap = new HashMap<>();
        for (String name : allServiceNames) {
            ServiceNode node = new ServiceNode(name, new HashSet<>());
            nodeMap.put(name, serviceNodeRepository.save(node));
        }

        // 2. Map dependencies
        for (Map.Entry<String, List<String>> entry : topology.entrySet()) {
            ServiceNode parent = nodeMap.get(entry.getKey());
            if (parent != null && entry.getValue() != null) {
                for (String depName : entry.getValue()) {
                    ServiceNode depNode = nodeMap.get(depName);
                    if (depNode != null) {
                        parent.getDependencies().add(depNode);
                    }
                }
                serviceNodeRepository.save(parent);
            }
        }
    }

    @Transactional(readOnly = true)
    public Map<String, List<String>> getTopologyMap() {
        List<ServiceNode> nodes = serviceNodeRepository.findAll();
        Map<String, List<String>> adjList = new HashMap<>();
        for (ServiceNode node : nodes) {
            List<String> deps = new ArrayList<>();
            for (ServiceNode dep : node.getDependencies()) {
                deps.add(dep.getServiceName());
            }
            adjList.put(node.getServiceName(), deps);
        }
        return adjList;
    }
}
