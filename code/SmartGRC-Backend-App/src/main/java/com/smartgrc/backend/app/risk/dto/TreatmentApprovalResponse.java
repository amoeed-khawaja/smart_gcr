package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskTreatmentApproval;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-R6: Response for treatment approval.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TreatmentApprovalResponse {
    private Long id;
    private Long riskId;
    private Long treatmentDecisionId;
    private Long approverId;
    private String approverName;
    private Long requestedById;
    private String requestedByName;
    private RiskTreatmentApproval.TreatmentApprovalDecision decision;
    private String comments;
    private RiskTreatmentApproval.TreatmentApprovalStatus status;
    private String changeRequestDetails;
    private Instant requestedAt;
    private Instant decisionDate;
    private Instant dueDate;
}

