package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ApprovalDecision;
import lombok.Data;

/**
 * UC-C4: Request to make an approval decision.
 */
@Data
public class ApprovalDecisionRequest {
    private ApprovalDecision decision; // APPROVE / REJECT / REQUEST_CHANGES
    private String comments; // Decision comments
    private String changeRequestDetails; // Required if REQUEST_CHANGES
}

