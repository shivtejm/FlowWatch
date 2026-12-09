
package com.example.FlowWatch.scheduler;

import com.example.FlowWatch.entity.MonitoredEndpoint;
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
import java.util.concurrent.ExecutorService;

@Component
public class EndpointSheduler {

    private static final Logger log =
            LoggerFactory.getLogger(EndpointSheduler.class);

    private final MonitoredEndpointRepository endpointRepository;
    private final HealthCheckService healthCheckService;
    private final ExecutorService healthCheckExecutor;

    private final ConcurrentMap<Long, Instant> lastCheckedAt =
            new ConcurrentHashMap<>();

    public EndpointSheduler(
            MonitoredEndpointRepository endpointRepository,
            HealthCheckService healthCheckService,
            ExecutorService healthCheckExecutor) {

        this.endpointRepository = endpointRepository;
        this.healthCheckService = healthCheckService;
        this.healthCheckExecutor = healthCheckExecutor;
    }

    // Poll enabled endpoints every 5 seconds.
    @Scheduled(fixedDelay = 5000)
    public void checkDueEndpoints() {

        List<MonitoredEndpoint> endpoints =
                endpointRepository.findByEnabledTrue();

        Instant now = Instant.now();

        for (MonitoredEndpoint endpoint : endpoints) {
            Long endpointId = endpoint.getId();

            try {
                int intervalMinutes =
                        endpoint.getIntervalMinutes() != null
                                ? endpoint.getIntervalMinutes()
                                : 5;

                Instant lastCheck = lastCheckedAt.get(endpointId);

                boolean isDue = lastCheck == null
                        || !now.isBefore(
                        lastCheck.plusSeconds(
                                intervalMinutes * 60L
                        )
                );

                if (!isDue) {
                    continue;
                }

                // Submit the check to the bounded thread pool.
                healthCheckExecutor.submit(() -> {
                    try {
                        log.info(
                                "Checking endpoint ID: {}, URL: {}",
                                endpointId,
                                endpoint.getUrl()
                        );

                        healthCheckService.checkEndpoint(endpoint);

                        log.info(
                                "Health check completed for endpoint ID: {}",
                                endpointId
                        );

                    } catch (Exception ex) {
                        log.error(
                                "Health check failed for endpoint ID: {}",
                                endpointId,
                                ex
                        );
                    }
                });

                // Prevent the same endpoint being resubmitted every 5 seconds.
                lastCheckedAt.put(endpointId, now);

            } catch (Exception ex) {
                log.error(
                        "Could not schedule endpoint ID: {}",
                        endpointId,
                        ex
                );
            }
        }
    }
}
