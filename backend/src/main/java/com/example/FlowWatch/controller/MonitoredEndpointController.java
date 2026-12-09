package com.example.FlowWatch.controller;

import com.example.FlowWatch.entity.CheckResult;
import com.example.FlowWatch.entity.MonitoredEndpoint;
import com.example.FlowWatch.service.MonitoredEndpointService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/endpoints")
public class MonitoredEndpointController {
    private final MonitoredEndpointService endpointService;

    public MonitoredEndpointController(MonitoredEndpointService endpointService){
        this.endpointService = endpointService;
    }

    @PostMapping
    public MonitoredEndpoint createEndpoint(@RequestBody MonitoredEndpoint endpoint){
        return endpointService.saveEndpoint(endpoint);
    }

    @GetMapping
    public List<MonitoredEndpoint> getAllEndpoints(){
        return endpointService.getAllEndpoints();
    }

    @GetMapping("/{id}")
    public MonitoredEndpoint getEndpointByid(@PathVariable Long id){
        return endpointService.getEndpointById(id);
    }

    @PostMapping("/{id}/check")
    public CheckResult checkEndpoint(@PathVariable Long id) {
        return endpointService.checkEndpoint(id);
    }
    @DeleteMapping("/{id}")
    public void deleteEndpoint(@PathVariable Long id){
        endpointService.deleteEndpoint(id);
    }

    @DeleteMapping
    public void deleteAllEndpoint(){
        endpointService.deleteAllEndpoint();
    }
}
