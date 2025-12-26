package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.user.entity.User;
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

    // UC-U1, UC-U3: Standardized severity scale
    @Enumerated(EnumType.STRING)
    @Column(name = "severity", length = 20)
    private FindingSeverity severity; // CRITICAL, HIGH, MEDIUM, LOW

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
    @JoinColumn(name = "policy_id", nullable = true)
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    // Evidence list
    @OneToMany(mappedBy = "finding", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AuditEvidence> evidenceItems = new HashSet<>();

    // UC-U3: Link to audit test that generated this finding
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_test_id")
    private AuditTest auditTest;

    // UC-U1: Recommendation for corrective action
    @Column(columnDefinition = "TEXT")
    private String recommendation; // Recommendation for fixing the issue

    // UC-U1: Management review/sign-off for high severity
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private User reviewedBy; // Management reviewer

    private java.time.Instant reviewedAt; // When reviewed

    @Column(length = 2000)
    private String reviewComments; // Review comments
}
