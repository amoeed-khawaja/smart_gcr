package com.smartgrc.backend.app.compliance.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.policy.entity.Policy;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "compliance_requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplianceRequirement extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String framework;   // "ISO 27001"

    @Column(nullable = false, length = 50)
    private String clauseCode;  // "A.9.2.1"

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    private String description;

    @Column(length = 50)
    private String region;      // "Global", "EU", "PK"

    // NEW (domain grouping like Access Control, Governance, etc.)
    @Column(length = 100)
    private String domain;

    // NEW (mandatory requirement = must have control implementation)
    @Column(nullable = false)
    private Boolean mandatory = true;

    // NEW (readiness score 0–100)
    @Column(name = "readiness_score")
    private Integer readinessScore;

    @ManyToMany(mappedBy = "complianceRequirements")
    private Set<Policy> policies = new HashSet<>();

    @ManyToMany(mappedBy = "complianceRequirements")
    private Set<Control> controls = new HashSet<>();

    // -----------------------
    // COMPUTE READINESS SCORE
    // -----------------------
    public void computeReadinessScore() {

        int base = controls.stream()
                .map(c -> c.getEffectivenessScore() != null ? c.getEffectivenessScore() : 50)
                .mapToInt(Integer::intValue)
                .max()
                .orElse(20); // low base when no controls exist

        int policyBonus = policies.isEmpty() ? 0 : 10;

        int mandatoryPenalty = (mandatory && controls.isEmpty()) ? -30 : 0;

        int score = base + policyBonus + mandatoryPenalty;

        this.readinessScore = Math.max(0, Math.min(100, score));
    }
}
