package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskStatus;
import lombok.*;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class RiskMonitoringEventResponse {
    private Long id;
    private RiskStatus previousStatus;
    private RiskStatus currentStatus;
    private Integer previousResidualScore;
    private Integer currentResidualScore;
    private String triggerReason;
    private Instant recordedAt;
}
