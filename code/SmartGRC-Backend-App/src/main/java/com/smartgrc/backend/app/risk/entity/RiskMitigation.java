package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.entity.ControlImplementation;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-R1: Links controls/implementations as mitigations for risks.
 */
@Entity
@Table(name = "risk_mitigations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskMitigation extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    // Can link either a Control or a ControlImplementation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "control_id", nullable = true)
    private Control control;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "implementation_id", nullable = true)
    private ControlImplementation implementation;

    @Column(columnDefinition = "TEXT")
    private String description; // How this mitigation addresses the risk

    @Column(length = 50)
    private String mitigationType; // "CONTROL" or "IMPLEMENTATION"

    // Effectiveness of this specific mitigation for this risk (1-100)
    private Integer effectiveness;
}

