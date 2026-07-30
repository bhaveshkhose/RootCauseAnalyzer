package com.project.RootCauseAnalyzer.controller;


import com.project.RootCauseAnalyzer.entity.Incident;
import com.project.RootCauseAnalyzer.entity.LogEntry;
import com.project.RootCauseAnalyzer.enums.Incidentseverity;
import com.project.RootCauseAnalyzer.enums.Incidentstatus;
import com.project.RootCauseAnalyzer.repository.IncidentRepository;
import com.project.RootCauseAnalyzer.service.IncidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/incidents")
public class testController {

    @Autowired
    IncidentRepository incidentRepository ;

    @Autowired
    IncidentService incidentService ;

    @GetMapping("/getLog")
    public ResponseEntity<List<LogEntry>> getLog(){

        List<LogEntry> entries = incidentService.getAllLogEntry();

        return ResponseEntity.status(HttpStatus.OK).body(entries);
    }


    @GetMapping
    public ResponseEntity<List<Incident>> getAllIncidents() {
        return ResponseEntity.ok(incidentRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<Incident> createIncident(@RequestBody Incident incident) {
        return ResponseEntity.ok(incidentRepository.save(incident));
    }

    @GetMapping("/getBy/{id}")
    public ResponseEntity<Incident> getIncidentById(@PathVariable Long id) {

        Optional<Incident> incident = incidentService.getIncidentById(id);

        if (incident.isPresent()) {
            return ResponseEntity.ok(incident.get());
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping("/createLog")
    public ResponseEntity<LogEntry> createLogEntry(@RequestBody LogEntry logEntry){
     LogEntry logEntry1 =  incidentService.createLogEntryService(logEntry);

     return ResponseEntity.status(HttpStatus.CREATED).body(logEntry1);

    }


}
