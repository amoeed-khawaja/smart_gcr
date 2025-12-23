package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskMonitoringEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface RiskMonitoringEventRepository
        extends JpaRepository<RiskMonitoringEvent, Long> {

    List<RiskMonitoringEvent> findByRisk_Id(Long riskId);

    List<RiskMonitoringEvent> findByRecordedAtAfter(Instant from);
}
