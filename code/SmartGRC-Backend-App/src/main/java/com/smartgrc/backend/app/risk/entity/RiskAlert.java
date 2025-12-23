package com.smartgrc.backend.app.risk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "risk_alerts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Risk risk;

    private String alertType;       // SCORE, STATUS, SLA
    private String message;

    private Boolean acknowledged = false;

    private Instant createdAt;
}
