package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-R6: Approval request and decision tracking for risk treatments.
 */
@Entity
@Table(name = "risk_treatment_approvals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskTreatmentApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "treatment_decision_id")
    private RiskTreatmentDecision treatmentDecision;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver; // Management Approver

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id")
    private User requestedBy; // Risk Manager who submitted for approval

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TreatmentApprovalDecision decision; // APPROVE / REJECT / REQUEST_CHANGES

    @Column(columnDefinition = "TEXT")
    private String comments; // Approval comments or change requests

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TreatmentApprovalStatus status; // PENDING / APPROVED / REJECTED / CHANGES_REQUESTED

    @Column(columnDefinition = "TEXT")
    private String changeRequestDetails; // Details if REQUEST_CHANGES

    private Instant requestedAt;
    private Instant decisionDate;
    private Instant dueDate; // For escalation tracking

    /**
     * UC-R6: Approval decision enum.
     */
    public enum TreatmentApprovalDecision {
        APPROVE,
        REJECT,
        REQUEST_CHANGES
    }

    /**
     * UC-R6: Approval status enum.
     */
    public enum TreatmentApprovalStatus {
        PENDING,
        APPROVED,
        REJECTED,
        CHANGES_REQUESTED
    }

    // Business Rule: Separation of duties - approver cannot be the same as requester
    public boolean violatesSeparationOfDuties() {
        return approver != null && requestedBy != null && approver.getId().equals(requestedBy.getId());
    }
}

