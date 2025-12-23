package com.smartgrc.backend.app.compliance.entity;

import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity(name = "ComplianceControl")
@Table(name = "compliance_controls")  // keep your existing table name
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Control {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "CTRL-001"
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id")
    private ControlRequirement requirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    // Optional link to a Policy that implements this control
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    // Optional link to a Risk this control treats
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    // Simple effectiveness indicator: 0-100 (later you can normalize)
    @Column(name = "effectiveness_score")
    private Integer effectivenessScore;

    @Column(name = "last_tested_date")
    private LocalDate lastTestedDate;

}
