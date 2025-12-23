package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.risk.entity.Risk;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "audit_findings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditFinding extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "NC-001", "OBS-03"
    @Column(nullable = false, length = 50)
    private String referenceCode;

    // ISO clause / control reference, e.g. "A.9.2.1"
    @Column(length = 100)
    private String clauseRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NonconformityType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FindingStatus status = FindingStatus.OPEN;

    @Column(length = 2000)
    private String statement;          // Finding statement

    @Column(length = 2000)
    private String rootCause;

    @Column(length = 2000)
    private String correctiveAction;

    @Column(length = 2000)
    private String correctiveActionPlan;

    private LocalDate targetClosureDate;
    private LocalDate actualClosureDate;

    // Link to the parent audit
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_id", nullable = false)
    private Audit audit;

    // GRC links
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "control_id")
    private Control control;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compliance_requirement_id")
    private ComplianceRequirement complianceRequirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    // Evidence list
    @OneToMany(mappedBy = "finding", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AuditEvidence> evidenceItems = new HashSet<>();
}
