package com.smartgrc.backend.app.control.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-C4: Approval request and decision tracking for controls and implementations.
 */
@Entity
@Table(name = "control_approvals")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Can approve either a Control or a ControlImplementation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "control_id", nullable = true)
    private Control control;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "implementation_id", nullable = true)
    private ControlImplementation implementation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id")
    private User requestedBy; // Who submitted for approval

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ApprovalDecision decision; // APPROVE / REJECT / REQUEST_CHANGES

    @Column(columnDefinition = "TEXT")
    private String comments; // Approval comments or change requests

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private ApprovalStatus status; // PENDING / APPROVED / REJECTED / CHANGES_REQUESTED

    @Column(columnDefinition = "TEXT")
    private String changeRequestDetails; // Details if REQUEST_CHANGES

    private Instant requestedAt;
    private Instant decisionDate;
    private Instant dueDate; // For escalation tracking

    @Column(length = 100)
    private String approvalType; // "CONTROL" or "IMPLEMENTATION"

    // Business Rule: Separation of duties - approver cannot be the same as requester
    public boolean violatesSeparationOfDuties() {
        return approver != null && requestedBy != null && approver.getId().equals(requestedBy.getId());
    }
}

