package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-U1: Tracks scope change requests for audits with approval workflow.
 */
@Entity
@Table(name = "audit_scope_changes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditScopeChange extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audit_id", nullable = false)
    private Audit audit;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String originalScope; // Original scope before change

    @Column(columnDefinition = "TEXT", nullable = false)
    private String proposedScope; // Proposed new scope

    @Column(columnDefinition = "TEXT")
    private String justification; // Justification for scope change

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id")
    private User requestedBy; // Who requested the change

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver; // Who should approve

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    @Builder.Default
    private ScopeChangeStatus status = ScopeChangeStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ScopeChangeDecision decision; // APPROVE / REJECT / REQUEST_CHANGES

    @Column(columnDefinition = "TEXT")
    private String decisionComments; // Approval/rejection comments

    private Instant requestedAt;
    private Instant decisionDate;
    private Instant dueDate; // For escalation tracking

    /**
     * UC-U1: Scope change status enum.
     */
    public enum ScopeChangeStatus {
        PENDING,
        APPROVED,
        REJECTED,
        CHANGES_REQUESTED,
        CANCELLED
    }

    /**
     * UC-U1: Scope change decision enum.
     */
    public enum ScopeChangeDecision {
        APPROVE,
        REJECT,
        REQUEST_CHANGES
    }
}

