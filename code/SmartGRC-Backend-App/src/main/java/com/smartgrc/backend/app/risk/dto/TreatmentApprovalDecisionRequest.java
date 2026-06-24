package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskTreatmentApproval;
import lombok.Data;

/**
 * UC-R6: Request to make an approval decision.
 */
@Data
public class TreatmentApprovalDecisionRequest {
    private RiskTreatmentApproval.TreatmentApprovalDecision decision; // APPROVE / REJECT / REQUEST_CHANGES
    private String comments; // Decision comments
    private String changeRequestDetails; // If REQUEST_CHANGES, what needs to change
}

