package com.example.FlowWatch.service;

import com.example.FlowWatch.entity.CheckResult;
import com.example.FlowWatch.entity.MonitoredEndpoint;
import com.example.FlowWatch.entity.User;
import com.example.FlowWatch.repository.CheckResultRepository;
import com.example.FlowWatch.repository.IncidentRepository;
import com.example.FlowWatch.repository.MonitoredEndpointRepository;
import com.example.FlowWatch.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.util.List;

@Service
public class MonitoredEndpointService {
    private final MonitoredEndpointRepository endpointRepository;
    private final HealthCheckService healthCheckService;
    private final CheckResultRepository checkResultRepository;
    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;


    public MonitoredEndpointService(MonitoredEndpointRepository endpointRepository, HealthCheckService healthCheckService, CheckResultRepository checkResultRepository, IncidentRepository incidentRepository, UserRepository userRepository){
        this.endpointRepository = endpointRepository;
        this.healthCheckService = healthCheckService;
        this.checkResultRepository = checkResultRepository;
        this.incidentRepository = incidentRepository;
        this.userRepository = userRepository;
    }

    public List<MonitoredEndpoint> getAllEndpoints(){
        return endpointRepository.findAll();
    }

    public MonitoredEndpoint saveEndpoint(MonitoredEndpoint endpoint) {
        User user = userRepository.findById(1L)
                .orElseThrow(() ->
                        new RuntimeException("Test user with ID 1 not found"));

        endpoint.setUser(user);

        return endpointRepository.save(endpoint);
    }
    public MonitoredEndpoint getEndpointById(Long id) {
        return endpointRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Endpoint not found with ID: " + id));
    }

    public CheckResult checkEndpoint(Long id){
        MonitoredEndpoint endpoint = endpointRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Endpoint not found: "+id));
        return healthCheckService.checkEndpoint(endpoint);
    }

    public void deleteEndpoint(Long id) {
        endpointRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllEndpoint() {
        checkResultRepository.deleteAllInBatch();
        incidentRepository.deleteAllInBatch();
        endpointRepository.deleteAllInBatch();;
    }
}
