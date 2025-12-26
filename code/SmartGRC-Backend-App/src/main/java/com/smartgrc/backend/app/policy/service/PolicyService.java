package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyDTO;

import java.util.List;
import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import com.smartgrc.backend.app.policy.dto.PolicySearchCriteria;
import org.springframework.transaction.annotation.Transactional;
import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.policy.dto.PolicyDTO;


public interface PolicyService {

    PolicyDTO create(PolicyDTO dto);

    PolicyDTO update(Long id, PolicyDTO dto);

    void delete(Long id);

    PolicyDTO getById(Long id);

    List<PolicyDTO> getAll();

    List<PolicyDTO> getByCategory(Long categoryId);

    @Transactional(readOnly = true)
    PagedResponse<PolicyDTO> search(PolicySearchCriteria criteria);

    List<PolicyRiskSummary> getRisksForPolicy(Long policyId);

    void attachRisks(Long policyId, List<Long> riskIds);

    void detachRisk(Long policyId, Long riskId);

    // ----------------------------------------------------------------------
    // UC-Y1: Policy Lifecycle & User Acknowledgement
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.policy.dto.PolicyVersionDTO submitForApproval(Long policyVersionId, Long currentUserId);
    com.smartgrc.backend.app.policy.dto.PolicyVersionDTO publishPolicy(com.smartgrc.backend.app.policy.dto.PublishPolicyRequest request, Long currentUserId);
    com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse acknowledgePolicy(Long policyVersionId, com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementRequest request, Long currentUserId);
    List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> getPolicyAcknowledgements(Long policyVersionId);
    List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> getUserAcknowledgements(Long userId);
    List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> getOverdueAcknowledgements();
    void sendAcknowledgementReminders();
    com.smartgrc.backend.app.policy.dto.PolicyVersionDTO retirePolicy(Long policyId, String reason, Long currentUserId);

    // ----------------------------------------------------------------------
    // UC-Y2: Versioning & Change History
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.policy.dto.PolicyVersionDTO createNewVersion(Long policyId, com.smartgrc.backend.app.policy.dto.CreatePolicyVersionRequest request, Long currentUserId);
    com.smartgrc.backend.app.policy.dto.VersionDiffResponse getVersionDiff(Long fromVersionId, Long toVersionId);
    List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> getVersionHistory(Long policyId);
    void archiveOldVersion(Long versionId, Long currentUserId);

    // ----------------------------------------------------------------------
    // UC-Y3: Policy Review & Approval Workflow
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse createOrUpdateReviewSchedule(Long policyId, com.smartgrc.backend.app.policy.dto.ReviewScheduleRequest request, Long currentUserId);
    com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse getReviewSchedule(Long policyId);
    List<com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse> getPoliciesDueForReview();
    com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse submitReview(Long policyId, com.smartgrc.backend.app.policy.dto.ReviewScheduleRequest request, Long currentUserId);
    com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse makeApprovalDecision(Long policyVersionId, com.smartgrc.backend.app.policy.dto.ApprovalDecisionRequest request, Long currentUserId);
    List<com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse> getApprovalHistory(Long policyVersionId);
    List<com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse> getPendingApprovals(Long approverId);

    // ----------------------------------------------------------------------
    // UC-Y4: Publish Policies to End Users
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse createAudienceRule(Long policyVersionId, com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleRequest request);
    com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse updateAudienceRule(Long ruleId, com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleRequest request);
    void deleteAudienceRule(Long ruleId);
    List<com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse> getAudienceRules(Long policyVersionId);
    List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> getPublishedPoliciesForUser(Long userId);
    void unpublishPolicy(Long policyVersionId, Long currentUserId);

    // ----------------------------------------------------------------------
    // UC-Y5: Policy Acknowledgement / Awareness
    // ----------------------------------------------------------------------
    List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> getPoliciesRequiringAcknowledgement(Long userId);
    com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse getAcknowledgementStatus(Long policyVersionId, Long userId);
}
