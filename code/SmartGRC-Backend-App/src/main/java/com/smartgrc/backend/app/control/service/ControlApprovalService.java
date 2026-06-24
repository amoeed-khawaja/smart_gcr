package com.smartgrc.backend.app.control.service;

import com.smartgrc.backend.app.control.dto.ApprovalDecisionRequest;
import com.smartgrc.backend.app.control.dto.ApprovalRequest;
import com.smartgrc.backend.app.control.dto.ApprovalResponse;

import java.util.List;

/**
 * UC-C4: Service for managing control and implementation approvals.
 */
public interface ControlApprovalService {

    ApprovalResponse submitForApproval(Long controlId, Long implementationId, ApprovalRequest request, Long requestedById);

    ApprovalResponse makeDecision(Long approvalId, ApprovalDecisionRequest request, Long approverId);

    List<ApprovalResponse> getPendingApprovals(Long approverId);

    List<ApprovalResponse> getApprovalHistory(Long controlId, Long implementationId);

    ApprovalResponse getCurrentApprovalRequest(Long controlId, Long implementationId);
}

