package com.smartgrc.backend.app.risk.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "risk_monitoring_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskMonitoringEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JsonIgnore
    private Risk risk;

    @Enumerated(EnumType.STRING)
    private RiskStatus previousStatus;

    @Enumerated(EnumType.STRING)
    private RiskStatus currentStatus;

    private Integer previousResidualScore;
    private Integer currentResidualScore;

    private String triggerReason;   // SCORE_CHANGE, STATUS_CHANGE, SLA_BREACH

    private Instant recordedAt;
}
