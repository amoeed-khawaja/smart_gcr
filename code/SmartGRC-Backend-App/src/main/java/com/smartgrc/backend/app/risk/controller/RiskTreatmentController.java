package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.*;
import com.smartgrc.backend.app.risk.service.RiskTreatmentApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC-R6: Controller for risk treatment and approval workflow.
 */
@RestController
@RequestMapping("/api/risks")
@RequiredArgsConstructor
public class RiskTreatmentController {

    private final RiskTreatmentApprovalService treatmentApprovalService;

    // ---------------------------------------------------------------------
    // Treatment Decision Management
    // ---------------------------------------------------------------------

    @PostMapping("/{riskId}/treatment/decision")
    public ResponseEntity<TreatmentDecisionResponse> createTreatmentDecision(
            @PathVariable Long riskId,
            @RequestBody TreatmentDecisionRequest request) {
        return ResponseEntity.ok(treatmentApprovalService.createTreatmentDecision(riskId, request));
    }

    @GetMapping("/{riskId}/treatment/decision/current")
    public ResponseEntity<TreatmentDecisionResponse> getCurrentTreatmentDecision(
            @PathVariable Long riskId) {
        TreatmentDecisionResponse decision = treatmentApprovalService.getCurrentTreatmentDecision(riskId);
        return decision != null ? ResponseEntity.ok(decision) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{riskId}/treatment/decision/history")
    public ResponseEntity<List<TreatmentDecisionResponse>> getTreatmentDecisionHistory(
            @PathVariable Long riskId) {
        return ResponseEntity.ok(treatmentApprovalService.getTreatmentDecisionHistory(riskId));
    }

    // ---------------------------------------------------------------------
    // Approval Workflow
    // ---------------------------------------------------------------------

    @PostMapping("/{riskId}/treatment/approval/submit")
    public ResponseEntity<TreatmentApprovalResponse> submitForApproval(
            @PathVariable Long riskId,
            @RequestParam(required = false) Long decisionId,
            @RequestBody TreatmentApprovalRequest request,
            @RequestParam Long requestedById) {
        return ResponseEntity.ok(treatmentApprovalService.submitForApproval(riskId, decisionId, request, requestedById));
    }

    @PostMapping("/treatment/approvals/{approvalId}/decide")
    public ResponseEntity<TreatmentApprovalResponse> makeApprovalDecision(
            @PathVariable Long approvalId,
            @RequestBody TreatmentApprovalDecisionRequest request,
            @RequestParam Long approverId) {
        return ResponseEntity.ok(treatmentApprovalService.makeDecision(approvalId, request, approverId));
    }

    @GetMapping("/treatment/approvals/pending")
    public ResponseEntity<List<TreatmentApprovalResponse>> getPendingApprovals(
            @RequestParam Long approverId) {
        return ResponseEntity.ok(treatmentApprovalService.getPendingApprovals(approverId));
    }

    @GetMapping("/{riskId}/treatment/approval/current")
    public ResponseEntity<TreatmentApprovalResponse> getCurrentApprovalRequest(
            @PathVariable Long riskId) {
        TreatmentApprovalResponse approval = treatmentApprovalService.getCurrentApprovalRequest(riskId);
        return approval != null ? ResponseEntity.ok(approval) : ResponseEntity.notFound().build();
    }

    @GetMapping("/{riskId}/treatment/approval/history")
    public ResponseEntity<List<TreatmentApprovalResponse>> getApprovalHistory(
            @PathVariable Long riskId) {
        return ResponseEntity.ok(treatmentApprovalService.getApprovalHistory(riskId));
    }
}
