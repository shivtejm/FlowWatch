package com.example.FlowWatch.repository;

import com.example.FlowWatch.entity.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident,Long> {
    Page<Incident> findByEndpoint_IdOrderByStartedAtDesc(
            Long endpointId, Pageable pageable);
}
