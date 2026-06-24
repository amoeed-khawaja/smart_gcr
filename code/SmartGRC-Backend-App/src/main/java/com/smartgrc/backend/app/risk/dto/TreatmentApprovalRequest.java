package com.smartgrc.backend.app.risk.dto;

import lombok.Data;

/**
 * UC-R6: Request to submit treatment decision for approval.
 */
@Data
public class TreatmentApprovalRequest {
    private Long approverId; // Who should approve (optional - can be auto-assigned)
    private String comments; // Submission comments
}

