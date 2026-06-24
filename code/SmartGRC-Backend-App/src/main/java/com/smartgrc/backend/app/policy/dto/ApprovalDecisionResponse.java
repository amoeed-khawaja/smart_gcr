package com.smartgrc.backend.app.policy.dto;

import com.smartgrc.backend.app.policy.entity.ApprovalDecision;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * UC-Y1, UC-Y3: Response DTO for approval decisions.
 */
@Data
@Builder
public class ApprovalDecisionResponse {
    private Long id;
    private Long policyVersionId;
    private String policyTitle;
    private Integer policyVersionNumber;
    private Long approverId;
    private String approverUsername;
    private Long requestedById;
    private String requestedByUsername;
    private ApprovalDecision.ApprovalDecisionType decision;
    private String comments;
    private Instant decisionDate;
    private Instant requestedAt;
    private String approvalType;
}

