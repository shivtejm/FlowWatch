
package com.example.FlowWatch.dto;

import java.time.Instant;

public record EndpointStatsResponse(
        Long endpointId,
        String window,
        Instant since,
        long totalChecks,
        long successfulChecks,
        long failedChecks,
        double uptimePercentage,
        Double averageResponseTimeMs,
        Long p95ResponseTimeMs,
        String latestStatus,
        Instant latestCheckedAt
) {
}
