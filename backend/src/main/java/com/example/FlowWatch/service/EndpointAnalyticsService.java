
package com.example.FlowWatch.service;

import com.example.FlowWatch.dto.CheckHistoryResponse;
import com.example.FlowWatch.dto.EndpointStatsResponse;
import com.example.FlowWatch.entity.CheckResult;
import com.example.FlowWatch.repository.CheckResultRepository;
import com.example.FlowWatch.repository.MonitoredEndpointRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class EndpointAnalyticsService {

    private final CheckResultRepository checkResultRepository;
    private final MonitoredEndpointRepository endpointRepository;

    public EndpointAnalyticsService(
            CheckResultRepository checkResultRepository,
            MonitoredEndpointRepository endpointRepository) {
        this.checkResultRepository = checkResultRepository;
        this.endpointRepository = endpointRepository;
    }

    public Page<CheckHistoryResponse> getCheckHistory(
            Long endpointId, int page, int size) {

        validateEndpoint(endpointId);

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "checkedAt")
        );

        return checkResultRepository
                .findByEndpoint_IdOrderByCheckedAtDesc(
                        endpointId, pageable)
                .map(CheckHistoryResponse::from);
    }

    public EndpointStatsResponse getStats(
            Long endpointId, String window) {

        validateEndpoint(endpointId);

        Duration duration = parseWindow(window);
        String normalizedWindow =
                window.trim().toLowerCase(Locale.ROOT);

        Instant since = Instant.now().minus(duration);

        List<CheckResult> checks =
                checkResultRepository
                        .findByEndpoint_IdAndCheckedAtGreaterThanEqualOrderByCheckedAtAsc(
                                endpointId, since);

        long total = checks.size();

        long successful = checks.stream()
                .filter(CheckResult::isSuccess)
                .count();

        long failed = total - successful;

        double uptime = total == 0
                ? 0.0
                : (successful * 100.0) / total;

        // Calculate latency using successful checks with valid measurements.
        List<Long> responseTimes = checks.stream()
                .filter(CheckResult::isSuccess)
                .map(CheckResult::getResponseTimeMs)
                .filter(time -> time != null && time >= 0)
                .sorted()
                .toList();

        Double average = responseTimes.isEmpty()
                ? null
                : responseTimes.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);

        Long p95 = null;

        if (!responseTimes.isEmpty()) {
            int index = (int) Math.ceil(
                    0.95 * responseTimes.size()) - 1;

            p95 = responseTimes.get(index);
        }

        CheckResult latest = checks.isEmpty()
                ? null
                : checks.get(checks.size() - 1);

        return new EndpointStatsResponse(
                endpointId,
                normalizedWindow,
                since,
                total,
                successful,
                failed,
                Math.round(uptime * 100.0) / 100.0,
                average == null
                        ? null
                        : Math.round(average * 100.0) / 100.0,
                p95,
                latest == null ? "NO_DATA"
                        : latest.isSuccess() ? "UP" : "DOWN",
                latest == null ? null : latest.getCheckedAt()
        );
    }

    private Duration parseWindow(String window) {
        if (window == null) {
            throw new IllegalArgumentException(
                    "Window is required: 24h, 7d, or 30d");
        }

        return switch (window.trim().toLowerCase(Locale.ROOT)) {
            case "24h" -> Duration.ofHours(24);
            case "7d" -> Duration.ofDays(7);
            case "30d" -> Duration.ofDays(30);
            default -> throw new IllegalArgumentException(
                    "Unsupported window. Use 24h, 7d, or 30d");
        };
    }

    private void validateEndpoint(Long endpointId) {
        if (endpointId == null
                || !endpointRepository.existsById(endpointId)) {
            throw new IllegalArgumentException(
                    "Monitored endpoint not found: " + endpointId);
        }
    }
}
