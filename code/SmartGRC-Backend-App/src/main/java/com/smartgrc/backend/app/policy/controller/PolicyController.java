package com.smartgrc.backend.app.policy.controller;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.policy.dto.PolicyDTO;
import com.smartgrc.backend.app.policy.dto.PolicySearchCriteria;
import com.smartgrc.backend.app.policy.service.PolicyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


import java.util.List;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    @PostMapping("/search")
    public ResponseEntity<PagedResponse<PolicyDTO>> search(@RequestBody PolicySearchCriteria criteria) {
        PagedResponse<PolicyDTO> result = service.search(criteria);
        return ResponseEntity.ok(result);
    }


    @PostMapping
    public ResponseEntity<PolicyDTO> create(@RequestBody PolicyDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PolicyDTO> update(@PathVariable Long id,
                                            @RequestBody PolicyDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PolicyDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<PolicyDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/by-category/{categoryId}")
    public ResponseEntity<List<PolicyDTO>> getByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(service.getByCategory(categoryId));
    }

    // GET all risks linked to a policy
    @GetMapping("/{id}/risks")
    public ResponseEntity<List<PolicyRiskSummary>> getRisksForPolicy(@PathVariable Long id) {
        return ResponseEntity.ok(service.getRisksForPolicy(id));
    }

    // ATTACH risks to a policy
    @PostMapping("/{id}/risks")
    public ResponseEntity<Void> attachRisks(
            @PathVariable Long id,
            @RequestBody List<Long> riskIds) {

        service.attachRisks(id, riskIds);
        return ResponseEntity.ok().build();
    }

    // DETACH one risk from a policy
    @DeleteMapping("/{policyId}/risks/{riskId}")
    public ResponseEntity<Void> detachRisk(
            @PathVariable Long policyId,
            @PathVariable Long riskId) {

        service.detachRisk(policyId, riskId);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------------
    // UC-Y1: Policy Lifecycle & User Acknowledgement
    // ----------------------------------------------------------------------

    @PostMapping("/versions/{versionId}/submit-for-approval")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> submitForApproval(
            @PathVariable Long versionId) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.submitForApproval(versionId, currentUserId));
    }

    @PostMapping("/publish")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> publishPolicy(
            @RequestBody com.smartgrc.backend.app.policy.dto.PublishPolicyRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.publishPolicy(request, currentUserId));
    }

    @PostMapping("/versions/{versionId}/acknowledge")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> acknowledgePolicy(
            @PathVariable Long versionId,
            @RequestBody com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.acknowledgePolicy(versionId, request, currentUserId));
    }

    @GetMapping("/versions/{versionId}/acknowledgements")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse>> getPolicyAcknowledgements(
            @PathVariable Long versionId) {
        return ResponseEntity.ok(service.getPolicyAcknowledgements(versionId));
    }

    @GetMapping("/users/{userId}/acknowledgements")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse>> getUserAcknowledgements(
            @PathVariable Long userId) {
        return ResponseEntity.ok(service.getUserAcknowledgements(userId));
    }

    @GetMapping("/acknowledgements/overdue")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse>> getOverdueAcknowledgements() {
        return ResponseEntity.ok(service.getOverdueAcknowledgements());
    }

    @PostMapping("/acknowledgements/send-reminders")
    public ResponseEntity<Void> sendAcknowledgementReminders() {
        service.sendAcknowledgementReminders();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{policyId}/retire")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> retirePolicy(
            @PathVariable Long policyId,
            @RequestParam String reason) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.retirePolicy(policyId, reason, currentUserId));
    }

    // ----------------------------------------------------------------------
    // UC-Y2: Versioning & Change History
    // ----------------------------------------------------------------------

    @PostMapping("/{policyId}/versions")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> createNewVersion(
            @PathVariable Long policyId,
            @RequestBody com.smartgrc.backend.app.policy.dto.CreatePolicyVersionRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.createNewVersion(policyId, request, currentUserId));
    }

    @GetMapping("/versions/{fromVersionId}/diff/{toVersionId}")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.VersionDiffResponse> getVersionDiff(
            @PathVariable Long fromVersionId,
            @PathVariable Long toVersionId) {
        return ResponseEntity.ok(service.getVersionDiff(fromVersionId, toVersionId));
    }

    @PostMapping("/versions/{versionId}/archive")
    public ResponseEntity<Void> archiveOldVersion(@PathVariable Long versionId) {
        Long currentUserId = 1L; // TODO: Get from JWT
        service.archiveOldVersion(versionId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------------
    // UC-Y3: Policy Review & Approval Workflow
    // ----------------------------------------------------------------------

    @PostMapping("/{policyId}/review-schedule")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse> createOrUpdateReviewSchedule(
            @PathVariable Long policyId,
            @RequestBody com.smartgrc.backend.app.policy.dto.ReviewScheduleRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.createOrUpdateReviewSchedule(policyId, request, currentUserId));
    }

    @GetMapping("/{policyId}/review-schedule")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse> getReviewSchedule(
            @PathVariable Long policyId) {
        return ResponseEntity.ok(service.getReviewSchedule(policyId));
    }

    @GetMapping("/reviews/due")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse>> getPoliciesDueForReview() {
        return ResponseEntity.ok(service.getPoliciesDueForReview());
    }

    @PostMapping("/{policyId}/submit-review")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse> submitReview(
            @PathVariable Long policyId,
            @RequestBody com.smartgrc.backend.app.policy.dto.ReviewScheduleRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.submitReview(policyId, request, currentUserId));
    }

    @PostMapping("/versions/{versionId}/approval")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse> makeApprovalDecision(
            @PathVariable Long versionId,
            @RequestBody com.smartgrc.backend.app.policy.dto.ApprovalDecisionRequest request) {
        Long currentUserId = 1L; // TODO: Get from JWT
        return ResponseEntity.ok(service.makeApprovalDecision(versionId, request, currentUserId));
    }

    @GetMapping("/versions/{versionId}/approval-history")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse>> getApprovalHistory(
            @PathVariable Long versionId) {
        return ResponseEntity.ok(service.getApprovalHistory(versionId));
    }

    @GetMapping("/approvals/pending/{approverId}")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse>> getPendingApprovals(
            @PathVariable Long approverId) {
        return ResponseEntity.ok(service.getPendingApprovals(approverId));
    }

    // ----------------------------------------------------------------------
    // UC-Y4: Publish Policies to End Users
    // ----------------------------------------------------------------------

    @PostMapping("/versions/{versionId}/audience-rules")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse> createAudienceRule(
            @PathVariable Long versionId,
            @RequestBody com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleRequest request) {
        return ResponseEntity.ok(service.createAudienceRule(versionId, request));
    }

    @PutMapping("/audience-rules/{ruleId}")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse> updateAudienceRule(
            @PathVariable Long ruleId,
            @RequestBody com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleRequest request) {
        return ResponseEntity.ok(service.updateAudienceRule(ruleId, request));
    }

    @DeleteMapping("/audience-rules/{ruleId}")
    public ResponseEntity<Void> deleteAudienceRule(@PathVariable Long ruleId) {
        service.deleteAudienceRule(ruleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/versions/{versionId}/audience-rules")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse>> getAudienceRules(
            @PathVariable Long versionId) {
        return ResponseEntity.ok(service.getAudienceRules(versionId));
    }

    @GetMapping("/users/{userId}/published")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO>> getPublishedPoliciesForUser(
            @PathVariable Long userId) {
        return ResponseEntity.ok(service.getPublishedPoliciesForUser(userId));
    }

    @PostMapping("/versions/{versionId}/unpublish")
    public ResponseEntity<Void> unpublishPolicy(@PathVariable Long versionId) {
        Long currentUserId = 1L; // TODO: Get from JWT
        service.unpublishPolicy(versionId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------------
    // UC-Y5: Policy Acknowledgement / Awareness
    // ----------------------------------------------------------------------

    @GetMapping("/users/{userId}/requiring-acknowledgement")
    public ResponseEntity<List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO>> getPoliciesRequiringAcknowledgement(
            @PathVariable Long userId) {
        return ResponseEntity.ok(service.getPoliciesRequiringAcknowledgement(userId));
    }

    @GetMapping("/versions/{versionId}/acknowledgement-status/{userId}")
    public ResponseEntity<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> getAcknowledgementStatus(
            @PathVariable Long versionId,
            @PathVariable Long userId) {
        return ResponseEntity.ok(service.getAcknowledgementStatus(versionId, userId));
    }
}
