package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * UC-R6: Tracks risk treatment decisions with approval workflow.
 */
@Entity
@Table(name = "risk_treatment_decisions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskTreatmentDecision extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    @Enumerated(EnumType.STRING)
    @Column(name = "treatment_type", length = 50, nullable = false)
    private TreatmentType treatmentType;

    @Column(columnDefinition = "TEXT")
    private String plan; // Treatment plan details

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(columnDefinition = "TEXT")
    private String justification; // Why this treatment was selected

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by_id")
    private User decidedBy; // Risk Manager who made the decision

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", length = 50)
    private TreatmentDecisionApprovalStatus approvalStatus = TreatmentDecisionApprovalStatus.PENDING; // PENDING / APPROVED / REJECTED / CHANGES_REQUESTED

    @Column(columnDefinition = "TEXT")
    private String rejectionReason; // If rejected, why

    @Column(columnDefinition = "TEXT")
    private String changeRequestDetails; // If changes requested, what needs to change

    // UC-R6: Business Rule - Above appetite requires explicit approval
    private Boolean requiresApproval; // True if risk exceeds appetite threshold

    /**
     * UC-R6: Treatment decision approval status enum.
     */
    public enum TreatmentDecisionApprovalStatus {
        PENDING,              // Awaiting approval
        APPROVED,             // Approved by management
        REJECTED,             // Rejected - send back for revision
        CHANGES_REQUESTED     // Changes requested - needs revision
    }
}

