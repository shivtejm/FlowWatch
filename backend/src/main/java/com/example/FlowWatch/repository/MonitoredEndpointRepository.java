package com.example.FlowWatch.repository;

import com.example.FlowWatch.entity.MonitoredEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;;import java.util.List;

public interface MonitoredEndpointRepository extends JpaRepository<MonitoredEndpoint,Long> {
    Page<MonitoredEndpoint> findByUser_Id(
            Long userId, Pageable pageable);

    Page<MonitoredEndpoint> findByUser_IdAndEnvironment(
            Long userId, String environment, Pageable pageable);
    List<MonitoredEndpoint> findByEnabledTrue();
}
