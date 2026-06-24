package com.smartgrc.backend.app.policy.dto;

import com.smartgrc.backend.app.policy.entity.ApprovalDecision;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * UC-Y1, UC-Y3: Request DTO for approval decisions.
 */
@Data
public class ApprovalDecisionRequest {
    @NotNull
    private ApprovalDecision.ApprovalDecisionType decision; // APPROVE, REJECT, REQUEST_CHANGES
    
    private String comments; // Approval comments or change requests
    
    private String approvalType; // POLICY_PUBLICATION, POLICY_REVIEW, MINOR_CHANGE
}

