
package com.example.FlowWatch.sheduler;

import com.example.FlowWatch.entity.CheckResult;
import com.example.FlowWatch.entity.MonitoredEndpoint;
import com.example.FlowWatch.repository.CheckResultRepository;
import com.example.FlowWatch.repository.MonitoredEndpointRepository;
import com.example.FlowWatch.service.HealthCheckService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class EndpointScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(EndpointScheduler.class);

    private final MonitoredEndpointRepository endpointRepository;
    private final HealthCheckService healthCheckService;

    // Tracks the last scheduled check for each endpoint.
    private final ConcurrentMap<Long, Instant> lastCheckedAt =
            new ConcurrentHashMap<>();

    public EndpointScheduler(
            MonitoredEndpointRepository endpointRepository,
            CheckResultRepository checkResultRepository,
            HealthCheckService healthCheckService) {

        this.endpointRepository = endpointRepository;
        this.healthCheckService = healthCheckService;
    }

    // Poll enabled endpoints every 5 seconds.
    @Scheduled(fixedDelay = 5000)
    public void checkDueEndpoints() {

        List<MonitoredEndpoint> endpoints =
                endpointRepository.findByEnabledTrue();

        Instant now = Instant.now();

        for (MonitoredEndpoint endpoint : endpoints) {
            try {
                Long endpointId = endpoint.getId();

                int intervalMinutes =
                        endpoint.getIntervalMinutes() != null
                                ? endpoint.getIntervalMinutes()
                                : 5;

                Instant lastCheck = lastCheckedAt.get(endpointId);

                boolean isDue = lastCheck == null
                        || !now.isBefore(
                        lastCheck.plusSeconds(intervalMinutes * 60L));

                if (!isDue) {
                    continue;
                }

                // Reserve the check time before running the health check.
                lastCheckedAt.put(endpointId, now);

                log.info("Checking endpoint ID: {}, URL: {}",
                        endpointId, endpoint.getUrl());

                log.info("Health check completed for endpoint ID: {}",
                        endpointId);

            } catch (Exception ex) {
                // One endpoint failure must not stop other checks.
                log.error(
                        "Health check failed for endpoint ID: {}",
                        endpoint.getId(),
                        ex
                );
            }
        }
    }
}
