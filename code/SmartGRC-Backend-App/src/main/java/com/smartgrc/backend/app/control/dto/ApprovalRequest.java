package com.smartgrc.backend.app.control.dto;

import lombok.Data;

/**
 * UC-C4: Request to submit control/implementation for approval.
 */
@Data
public class ApprovalRequest {
    private Long approverId; // Who should approve (optional - can be auto-assigned)
    private String comments; // Submission comments
    private String approvalType; // "CONTROL" or "IMPLEMENTATION"
    private Long itemId; // Control ID or Implementation ID
}

