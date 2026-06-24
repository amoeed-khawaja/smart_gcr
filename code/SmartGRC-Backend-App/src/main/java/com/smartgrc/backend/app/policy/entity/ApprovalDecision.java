package com.smartgrc.backend.app.policy.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-Y1, UC-Y3: Approval decisions for policies and reviews.
 */
@Entity
@Table(name = "approval_decisions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_version_id", nullable = false)
    private PolicyVersion policyVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver; // Management Approver

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id")
    private User requestedBy; // Policy Owner who submitted for approval

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", length = 50, nullable = false)
    private ApprovalDecisionType decision; // APPROVE, REJECT, REQUEST_CHANGES

    @Column(columnDefinition = "TEXT")
    private String comments; // Approval comments or change requests

    @Column(name = "decision_date", nullable = false)
    private Instant decisionDate;

    @Column(name = "requested_at")
    private Instant requestedAt;

    @Column(name = "approval_type", length = 50)
    private String approvalType; // POLICY_PUBLICATION, POLICY_REVIEW, MINOR_CHANGE

    /**
     * UC-Y1, UC-Y3: Approval decision enum.
     */
    public enum ApprovalDecisionType {
        APPROVE,
        REJECT,
        REQUEST_CHANGES
    }

    @PrePersist
    public void onCreate() {
        if (this.decisionDate == null) {
            this.decisionDate = Instant.now();
        }
        if (this.requestedAt == null) {
            this.requestedAt = Instant.now();
        }
    }
}

