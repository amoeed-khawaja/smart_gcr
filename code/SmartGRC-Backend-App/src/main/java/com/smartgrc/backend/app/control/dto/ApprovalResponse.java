package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ApprovalDecision;
import com.smartgrc.backend.app.control.entity.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-C4: Response for approval requests and decisions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalResponse {
    private Long id;
    private Long controlId;
    private Long implementationId;
    private Long approverId;
    private String approverName;
    private Long requestedById;
    private String requestedByName;
    private ApprovalDecision decision;
    private ApprovalStatus status;
    private String comments;
    private String changeRequestDetails;
    private String approvalType; // "CONTROL" or "IMPLEMENTATION"
    private Instant requestedAt;
    private Instant decisionDate;
    private Instant dueDate;
}

