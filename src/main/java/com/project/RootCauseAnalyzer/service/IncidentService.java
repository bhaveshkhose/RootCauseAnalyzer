package com.project.RootCauseAnalyzer.service;

import com.project.RootCauseAnalyzer.entity.Incident;
import com.project.RootCauseAnalyzer.entity.LogEntry;
import com.project.RootCauseAnalyzer.repository.IncidentRepository;
import com.project.RootCauseAnalyzer.repository.LogEntryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class IncidentService {


    private IncidentRepository incidentRepository;
    private LogEntryRepository logEntryRepository ;

    public IncidentService(IncidentRepository incidentRepository , LogEntryRepository logEntryRepository) {
        this.incidentRepository = incidentRepository ;
        this.logEntryRepository = logEntryRepository;
    }



    public Optional<Incident> getIncidentById(long id){
        Optional<Incident> incidentOptional =  incidentRepository.findById(id);

        return incidentOptional ;
    }


    public LogEntry createLogEntryService(LogEntry logEntry){

        return  logEntryRepository.save(logEntry);
    }

    public List<LogEntry> getAllLogEntry(){

        List<LogEntry> optionalLog = logEntryRepository.findAll();

        return optionalLog ;
    }

}


