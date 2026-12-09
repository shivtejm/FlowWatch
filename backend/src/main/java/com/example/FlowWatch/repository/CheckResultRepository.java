package com.example.FlowWatch.repository;

import com.example.FlowWatch.entity.CheckResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface CheckResultRepository extends JpaRepository<CheckResult,Long> {
    // Paginated history, newest check first
    Page<CheckResult> findByEndpoint_IdOrderByCheckedAtDesc(
            Long endpointId, Pageable pageable);

    // Checks within the selected time window
    List<CheckResult> findByEndpoint_IdAndCheckedAtGreaterThanEqualOrderByCheckedAtAsc(
            Long endpointId, Instant since);

    boolean existsByEndpoint_Id(Long endpointId);
}
