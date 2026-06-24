package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ApprovalStatus;
import lombok.Data;

/**
 * UC-M4: Request for exception approval decision.
 */
@Data
public class ExceptionApprovalRequest {
    private ApprovalStatus decision; // APPROVED or REJECTED
    private String comments;
    private String rejectionReason; // Required if REJECTED
}

