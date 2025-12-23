package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.entity.RiskMonitoringEvent;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.repository.RiskMonitoringEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RiskMonitoringService {

    private final RiskMonitoringEventRepository repo;

    public void recordEvent(Risk risk,
                            RiskStatus oldStatus,
                            Integer oldResidualScore,
                            String reason) {

        repo.save(RiskMonitoringEvent.builder()
                .risk(risk)
                .previousStatus(oldStatus)
                .currentStatus(risk.getStatus())
                .previousResidualScore(oldResidualScore)
                .currentResidualScore(risk.getResidualScore())
                .triggerReason(reason)
                .recordedAt(Instant.now())
                .build());
    }
}
