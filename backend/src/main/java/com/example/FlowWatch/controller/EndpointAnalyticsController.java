
package com.example.FlowWatch.controller;

import com.example.FlowWatch.dto.CheckHistoryResponse;
import com.example.FlowWatch.dto.EndpointStatsResponse;
import com.example.FlowWatch.service.EndpointAnalyticsService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/endpoints/{id}")
public class EndpointAnalyticsController {

    private final EndpointAnalyticsService analyticsService;

    public EndpointAnalyticsController(
            EndpointAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/checks")
    public Page<CheckHistoryResponse> getCheckHistory(
            @PathVariable("id") Long endpointId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return analyticsService.getCheckHistory(
                endpointId, page, size);
    }

    @GetMapping("/stats")
    public EndpointStatsResponse getStats(
            @PathVariable("id") Long endpointId,
            @RequestParam(defaultValue = "24h") String window) {

        return analyticsService.getStats(endpointId, window);
    }
}
