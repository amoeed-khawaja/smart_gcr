package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "audits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Audit extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "AUD-ISO-2025-01"
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AuditType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AuditStatus status = AuditStatus.PLANNED;

    // Scope, objectives, criteria – ISO 19011 / ISO 27001 style
    @Column(length = 1000)
    private String scope;

    @Column(length = 1000)
    private String objectives;

    @Column(length = 1000)
    private String criteria;    // e.g. "ISO/IEC 27001:2022, Internal ISMS Policies"

    @Column(length = 200)
    private String standard;    // e.g. "ISO/IEC 27001:2022"

    // Dates
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;

    private LocalDate actualStartDate;
    private LocalDate actualEndDate;

    // Lead auditor and auditee / process owner
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_auditor_id")
    private User leadAuditor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auditee_owner_id")
    private User auditeeOwner;

    // Optional: audit team members
    @ManyToMany
    @JoinTable(
            name = "audit_team_members",
            joinColumns = @JoinColumn(name = "audit_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> teamMembers = new HashSet<>();

    // Findings
    @OneToMany(mappedBy = "audit", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AuditFinding> findings = new HashSet<>();

    // UC-U2: Link to engagement
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "engagement_id")
    private AuditEngagement engagement;

    // UC-U1: In-scope controls
    @OneToMany(mappedBy = "audit", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AuditControl> auditControls = new HashSet<>();

    // UC-U1: Lock results when audit is closed
    @Column(name = "is_locked")
    private Boolean isLocked = false; // UC-U1: Lock results when closed

    @Column(name = "locked_at")
    private java.time.Instant lockedAt; // When audit was locked

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by_id")
    private User lockedBy; // Who locked the audit

    // UC-U1: Reopen audit functionality
    @Column(name = "is_reopened")
    private Boolean isReopened = false; // Whether audit was reopened after closure

    @Column(name = "reopened_at")
    private java.time.Instant reopenedAt; // When audit was reopened

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reopened_by_id")
    private User reopenedBy; // Who reopened the audit

    @Column(columnDefinition = "TEXT")
    private String reopenReason; // Reason for reopening

    // UC-U1: Scope change tracking
    @OneToMany(mappedBy = "audit", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AuditScopeChange> scopeChanges = new HashSet<>();
}
