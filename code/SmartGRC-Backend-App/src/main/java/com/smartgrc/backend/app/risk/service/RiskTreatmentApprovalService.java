package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.*;

import java.util.List;

/**
 * UC-R6: Service for risk treatment approval workflow.
 */
public interface RiskTreatmentApprovalService {

    /**
     * UC-R6: Create a treatment decision and optionally submit for approval.
     */
    TreatmentDecisionResponse createTreatmentDecision(Long riskId, TreatmentDecisionRequest request);

    /**
     * UC-R6: Submit treatment decision for approval.
     */
    TreatmentApprovalResponse submitForApproval(Long riskId, Long decisionId, TreatmentApprovalRequest request, Long requestedById);

    /**
     * UC-R6: Make approval decision (approve/reject/request changes).
     */
    TreatmentApprovalResponse makeDecision(Long approvalId, TreatmentApprovalDecisionRequest request, Long approverId);

    /**
     * UC-R6: Get pending approvals for an approver.
     */
    List<TreatmentApprovalResponse> getPendingApprovals(Long approverId);

    /**
     * UC-R6: Get approval history for a risk.
     */
    List<TreatmentApprovalResponse> getApprovalHistory(Long riskId);

    /**
     * UC-R6: Get current pending approval for a risk.
     */
    TreatmentApprovalResponse getCurrentApprovalRequest(Long riskId);

    /**
     * UC-R6: Get treatment decision history for a risk.
     */
    List<TreatmentDecisionResponse> getTreatmentDecisionHistory(Long riskId);

    /**
     * UC-R6: Get current treatment decision for a risk.
     */
    TreatmentDecisionResponse getCurrentTreatmentDecision(Long riskId);
}

