package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyDTO;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.entity.PolicyCategory;
import com.smartgrc.backend.app.policy.entity.PolicyVersion;
import com.smartgrc.backend.app.policy.mapper.PolicyMapper;
import com.smartgrc.backend.app.policy.repository.PolicyCategoryRepository;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import com.smartgrc.backend.app.policy.repository.PolicyVersionRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
// plus existing imports
import com.smartgrc.backend.app.policy.dto.PolicySearchCriteria;
import com.smartgrc.backend.app.policy.spec.PolicySpecification;
import com.smartgrc.backend.app.common.dto.PagedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import com.smartgrc.backend.app.user.entity.User;
import java.time.Instant;

@Service
@Transactional
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;
    private final PolicyCategoryRepository categoryRepository;
    private final PolicyMapper mapper;
    private final PolicyVersionRepository policyVersionRepository;
    private final RiskRepository riskRepository;
    private final PolicyMapper policyMapper;
    
    // New repositories for UC-Y1 to UC-Y5
    private final com.smartgrc.backend.app.policy.repository.PolicyAcknowledgementRepository acknowledgementRepository;
    private final com.smartgrc.backend.app.policy.repository.ReviewScheduleRepository reviewScheduleRepository;
    private final com.smartgrc.backend.app.policy.repository.ApprovalDecisionRepository approvalDecisionRepository;
    private final com.smartgrc.backend.app.policy.repository.PolicyAudienceRuleRepository audienceRuleRepository;
    private final com.smartgrc.backend.app.policy.repository.PolicyNotificationRepository notificationRepository;
    private final com.smartgrc.backend.app.policy.repository.VersionDiffRepository versionDiffRepository;
    private final com.smartgrc.backend.app.user.repository.UserRepository userRepository;
    private final com.smartgrc.backend.app.user.repository.RoleRepository roleRepository;


    public PolicyServiceImpl(PolicyRepository policyRepository,
                             PolicyCategoryRepository categoryRepository,
                             PolicyVersionRepository policyVersionRepository,
                             PolicyMapper mapper,
                             RiskRepository riskRepository, 
                             PolicyMapper policyMapper,
                             com.smartgrc.backend.app.policy.repository.PolicyAcknowledgementRepository acknowledgementRepository,
                             com.smartgrc.backend.app.policy.repository.ReviewScheduleRepository reviewScheduleRepository,
                             com.smartgrc.backend.app.policy.repository.ApprovalDecisionRepository approvalDecisionRepository,
                             com.smartgrc.backend.app.policy.repository.PolicyAudienceRuleRepository audienceRuleRepository,
                             com.smartgrc.backend.app.policy.repository.PolicyNotificationRepository notificationRepository,
                             com.smartgrc.backend.app.policy.repository.VersionDiffRepository versionDiffRepository,
                             com.smartgrc.backend.app.user.repository.UserRepository userRepository,
                             com.smartgrc.backend.app.user.repository.RoleRepository roleRepository) {
        this.policyRepository = policyRepository;
        this.categoryRepository = categoryRepository;
        this.policyVersionRepository = policyVersionRepository;
        this.mapper = mapper;
        this.riskRepository = riskRepository;
        this.policyMapper = policyMapper;
        this.acknowledgementRepository = acknowledgementRepository;
        this.reviewScheduleRepository = reviewScheduleRepository;
        this.approvalDecisionRepository = approvalDecisionRepository;
        this.audienceRuleRepository = audienceRuleRepository;
        this.notificationRepository = notificationRepository;
        this.versionDiffRepository = versionDiffRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }



    /*public PolicyServiceImpl(PolicyRepository policyRepository,
                             PolicyCategoryRepository categoryRepository,
                             PolicyMapper mapper, PolicyVersionRepository policyVersionRepository) {
        this.policyRepository = policyRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
        this.policyVersionRepository = policyVersionRepository;
    }*/

    @Override
    public PolicyDTO create(PolicyDTO dto) {
        Policy entity = mapper.toEntity(dto);

        PolicyCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("PolicyCategory not found: " + dto.getCategoryId()));
        entity.setCategory(category);

        // start with version 1
        entity.setCurrentVersionNumber(1);

        Policy saved = policyRepository.save(entity);

        // create initial version snapshot
        createVersionSnapshot(saved);

        return mapper.toDto(saved);
    }


    @Override
    public PolicyDTO update(Long id, PolicyDTO dto) {
        Policy existing = policyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + id));

        // update fields from DTO (except category which we handle separately)
        mapper.updateEntityFromDto(dto, existing);

        if (dto.getCategoryId() != null) {
            PolicyCategory category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("PolicyCategory not found: " + dto.getCategoryId()));
            existing.setCategory(category);
        }

        // increment version number
        Integer currentVersion = existing.getCurrentVersionNumber();
        if (currentVersion == null) {
            currentVersion = 0;
        }
        existing.setCurrentVersionNumber(currentVersion + 1);

        Policy saved = policyRepository.save(existing);

        // create new version snapshot
        createVersionSnapshot(saved);

        return mapper.toDto(saved);
    }

    @Override
    public void delete(Long id) {
        if (!policyRepository.existsById(id)) {
            throw new IllegalArgumentException("Policy not found: " + id);
        }
        policyRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyDTO getById(Long id) {
        Policy entity = policyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + id));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDTO> getAll() {
        return mapper.toDtoList(policyRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDTO> getByCategory(Long categoryId) {
        List<Policy> policies = policyRepository.findByCategory_Id(categoryId);
        return mapper.toDtoList(policies);
    }

    private void createVersionSnapshot(Policy policy) {
        PolicyVersion version = new PolicyVersion();
        version.setPolicy(policy);
        version.setVersionNumber(policy.getCurrentVersionNumber());
        version.setCode(policy.getCode());
        version.setTitle(policy.getTitle());
        version.setDescription(policy.getDescription());
        version.setStatus(String.valueOf(policy.getStatus()));
        version.setEffectiveFrom(policy.getEffectiveFrom());
        version.setEffectiveTo(policy.getEffectiveTo());

        // If your Policy has some equivalent of "active", you can map it here later.
        // For now, we just mark historical versions as active=true by default.
        version.setActive(Boolean.TRUE);

        version.setCreatedAt(Instant.now());
        version.setUpdatedAt(Instant.now());

        policyVersionRepository.save(version);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PolicyDTO> search(PolicySearchCriteria criteria) {

        Sort sort = Sort.by("code").ascending();
        PageRequest pageable = PageRequest.of(0, 50, sort);

        Specification<Policy> spec = PolicySpecification.build(criteria);

        Page<Policy> page = policyRepository.findAll(spec, pageable);

        List<PolicyDTO> dtoList = page.getContent()
                .stream()
                .map(policyMapper::toDto)
                .collect(Collectors.toList());

        return PagedResponse.<PolicyDTO>builder()
                .content(dtoList)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .page(page.getNumber())
                .size(page.getSize())
                .last(page.isLast())   // 👈 this was the only missing bit
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyRiskSummary> getRisksForPolicy(Long policyId) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        return policy.getRisks().stream()
                .map(risk -> PolicyRiskSummary.builder()
                        .id(risk.getId())
                        .code(risk.getCode())
                        .title(risk.getTitle())
                        .category(
                                risk.getCategory() != null
                                        ? risk.getCategory().getTitle()   // 👈 convert entity → String
                                        : null
                        )
                        .status(risk.getStatus())
                        .inherentScore(risk.getInherentScore())
                        .residualScore(risk.getResidualScore())
                        .build())
                .toList();
    }


    @Override
    public void attachRisks(Long policyId, List<Long> riskIds) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        for (Long riskId : riskIds) {
            Risk risk = riskRepository.findById(riskId)
                    .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));
            policy.getRisks().add(risk);
        }

        policyRepository.save(policy);
    }

    @Override
    public void detachRisk(Long policyId, Long riskId) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        policy.getRisks().removeIf(r -> r.getId().equals(riskId));

        policyRepository.save(policy);
    }

    // ----------------------------------------------------------------------
    // UC-Y1: Policy Lifecycle & User Acknowledgement
    // ----------------------------------------------------------------------

    @Override
    public com.smartgrc.backend.app.policy.dto.PolicyVersionDTO submitForApproval(Long policyVersionId, Long currentUserId) {
        PolicyVersion version = policyVersionRepository.findById(policyVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Policy version not found: " + policyVersionId));

        // UC-Y1: Set status to PENDING_APPROVAL
        version.setStatus("PENDING_APPROVAL");
        version.setUpdatedAt(Instant.now());

        PolicyVersion saved = policyVersionRepository.save(version);
        return toPolicyVersionDTO(saved);
    }

    @Override
    public com.smartgrc.backend.app.policy.dto.PolicyVersionDTO publishPolicy(
            com.smartgrc.backend.app.policy.dto.PublishPolicyRequest request, Long currentUserId) {
        PolicyVersion version = policyVersionRepository.findById(request.getPolicyVersionId())
                .orElseThrow(() -> new IllegalArgumentException("Policy version not found: " + request.getPolicyVersionId()));

        // UC-Y1: Business rule - must be approved before publishing
        if (!"APPROVED".equals(version.getStatus())) {
            throw new IllegalStateException("Policy version must be approved before publishing");
        }

        // UC-Y1: Archive old published version
        policyVersionRepository.findByPolicyIdAndIsPublishedTrue(version.getPolicy().getId())
                .ifPresent(oldVersion -> {
                    oldVersion.setIsPublished(false);
                    oldVersion.setIsArchived(true);
                    oldVersion.setArchivedAt(Instant.now());
                    policyVersionRepository.save(oldVersion);
                });

        // UC-Y1: Publish new version
        version.setIsPublished(true);
        version.setPublishedAt(Instant.now());
        version.setPublishedBy(userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + currentUserId)));
        version.setStatus("PUBLISHED");
        version.setUpdatedAt(Instant.now());

        PolicyVersion saved = policyVersionRepository.save(version);

        // UC-Y4: Create audience rules
        if (request.getAudienceRules() != null && !request.getAudienceRules().isEmpty()) {
            for (com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleRequest ruleRequest : request.getAudienceRules()) {
                createAudienceRule(saved.getId(), ruleRequest);
            }
        }

        // UC-Y4: Send notifications if requested
        if (Boolean.TRUE.equals(request.getNotifyUsers())) {
            sendPolicyPublicationNotifications(saved);
        }

        // UC-Y1: Trigger acknowledgements if required
        if (Boolean.TRUE.equals(saved.getRequiresAcknowledgement())) {
            createAcknowledgementRecords(saved);
        }

        return toPolicyVersionDTO(saved);
    }

    @Override
    public com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse acknowledgePolicy(
            Long policyVersionId, com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementRequest request, Long currentUserId) {
        PolicyVersion version = policyVersionRepository.findById(policyVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Policy version not found: " + policyVersionId));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + currentUserId));

        // UC-Y5: Check if already acknowledged
        com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement existing = 
            acknowledgementRepository.findByPolicyVersionIdAndUserId(policyVersionId, currentUserId)
                .orElse(null);

        com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement acknowledgement;
        if (existing != null) {
            // Update existing acknowledgement
            existing.setAcknowledgedAt(Instant.now());
            existing.setAcknowledgedVersionNumber(version.getVersionNumber());
            existing.setIsOverdue(false);
            if (request.getNotes() != null) {
                existing.setNotes(request.getNotes());
            }
            acknowledgement = acknowledgementRepository.save(existing);
        } else {
            // Create new acknowledgement
            acknowledgement = com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement.builder()
                    .policyVersion(version)
                    .user(user)
                    .acknowledgedVersionNumber(version.getVersionNumber())
                    .notes(request.getNotes())
                    .build();
            acknowledgement = acknowledgementRepository.save(acknowledgement);
        }

        return toAcknowledgementResponse(acknowledgement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> getPolicyAcknowledgements(Long policyVersionId) {
        return acknowledgementRepository.findByPolicyVersionId(policyVersionId).stream()
                .map(this::toAcknowledgementResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> getUserAcknowledgements(Long userId) {
        return acknowledgementRepository.findByUserId(userId).stream()
                .map(this::toAcknowledgementResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse> getOverdueAcknowledgements() {
        return acknowledgementRepository.findOverdueAcknowledgements(java.time.LocalDate.now()).stream()
                .map(this::toAcknowledgementResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void sendAcknowledgementReminders() {
        // UC-Y1, UC-Y5: Send reminders for overdue acknowledgements
        List<com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement> overdue = 
            acknowledgementRepository.findOverdueAcknowledgements(java.time.LocalDate.now());

        for (com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement ack : overdue) {
            if (!ack.getReminderSent()) {
                // Send reminder notification
                com.smartgrc.backend.app.policy.entity.PolicyNotification notification = 
                    com.smartgrc.backend.app.policy.entity.PolicyNotification.builder()
                        .policyVersion(ack.getPolicyVersion())
                        .recipient(ack.getUser())
                        .notificationType("ACKNOWLEDGEMENT_REMINDER")
                        .subject("Reminder: Policy Acknowledgement Required")
                        .message(String.format("You have not yet acknowledged policy: %s (Version %d). Please acknowledge by %s.",
                                ack.getPolicyVersion().getTitle(),
                                ack.getPolicyVersion().getVersionNumber(),
                                ack.getAcknowledgementDeadline()))
                        .build();
                notificationRepository.save(notification);

                ack.setReminderSent(true);
                ack.setLastReminderSentAt(Instant.now());
                acknowledgementRepository.save(ack);
            }
        }
    }

    @Override
    public com.smartgrc.backend.app.policy.dto.PolicyVersionDTO retirePolicy(Long policyId, String reason, Long currentUserId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        // UC-Y1: Retire all versions
        List<PolicyVersion> versions = policyVersionRepository.findByPolicy_IdOrderByVersionNumberDesc(policyId);
        for (PolicyVersion version : versions) {
            if (!version.getIsRetired()) {
                version.setIsRetired(true);
                version.setRetiredAt(Instant.now());
                version.setStatus("RETIRED");
                version.setIsPublished(false);
                policyVersionRepository.save(version);
            }
        }

        policy.setStatus(com.smartgrc.backend.app.policy.entity.PolicyStatus.RETIRED);
        policyRepository.save(policy);

        // Return the latest version
        PolicyVersion latestVersion = versions.isEmpty() ? null : versions.get(0);
        return latestVersion != null ? toPolicyVersionDTO(latestVersion) : null;
    }

    // ----------------------------------------------------------------------
    // UC-Y2: Versioning & Change History
    // ----------------------------------------------------------------------

    @Override
    public com.smartgrc.backend.app.policy.dto.PolicyVersionDTO createNewVersion(
            Long policyId, com.smartgrc.backend.app.policy.dto.CreatePolicyVersionRequest request, Long currentUserId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        // UC-Y2: Get current version number and increment
        Integer nextVersionNumber = policy.getCurrentVersionNumber() != null ? 
            policy.getCurrentVersionNumber() + 1 : 1;

        // UC-Y2: Archive old version
        policyVersionRepository.findByPolicyIdAndActiveTrue(policyId)
                .ifPresent(oldVersion -> {
                    oldVersion.setActive(false);
                    oldVersion.setIsArchived(true);
                    oldVersion.setArchivedAt(Instant.now());
                    policyVersionRepository.save(oldVersion);
                });

        // UC-Y2: Create new version
        PolicyVersion newVersion = PolicyVersion.builder()
                .policy(policy)
                .versionNumber(nextVersionNumber)
                .code(request.getCode() != null ? request.getCode() : policy.getCode())
                .title(request.getTitle() != null ? request.getTitle() : policy.getTitle())
                .description(request.getDescription() != null ? request.getDescription() : policy.getDescription())
                .content(request.getContent())
                .attachmentPaths(request.getAttachmentPaths())
                .status("DRAFT")
                .active(true)
                .requiresAcknowledgement(request.getRequiresAcknowledgement() != null ? request.getRequiresAcknowledgement() : false)
                .acknowledgementDeadlineDays(request.getAcknowledgementDeadlineDays())
                .minorChange(request.getMinorChange() != null ? request.getMinorChange() : false)
                .build();
        newVersion.setCreatedAt(Instant.now());
        newVersion.setUpdatedAt(Instant.now());

        PolicyVersion saved = policyVersionRepository.save(newVersion);

        // UC-Y2: Generate version diff if previous version exists
        policyVersionRepository.findByPolicyIdAndActiveTrue(policyId)
                .ifPresent(previousVersion -> {
                    if (!previousVersion.getId().equals(saved.getId())) {
                        generateVersionDiff(previousVersion, saved);
                    }
                });

        policy.setCurrentVersionNumber(nextVersionNumber);
        policyRepository.save(policy);

        return toPolicyVersionDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public com.smartgrc.backend.app.policy.dto.VersionDiffResponse getVersionDiff(Long fromVersionId, Long toVersionId) {
        com.smartgrc.backend.app.policy.entity.VersionDiff diff = versionDiffRepository
                .findByFromVersionIdAndToVersionId(fromVersionId, toVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Version diff not found"));

        return toVersionDiffResponse(diff);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> getVersionHistory(Long policyId) {
        return policyVersionRepository.findByPolicy_IdOrderByVersionNumberDesc(policyId).stream()
                .map(this::toPolicyVersionDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void archiveOldVersion(Long versionId, Long currentUserId) {
        PolicyVersion version = policyVersionRepository.findById(versionId)
                .orElseThrow(() -> new IllegalArgumentException("Policy version not found: " + versionId));

        version.setIsArchived(true);
        version.setArchivedAt(Instant.now());
        version.setActive(false);
        policyVersionRepository.save(version);
    }

    // ----------------------------------------------------------------------
    // UC-Y3: Policy Review & Approval Workflow
    // ----------------------------------------------------------------------

    @Override
    public com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse createOrUpdateReviewSchedule(
            Long policyId, com.smartgrc.backend.app.policy.dto.ReviewScheduleRequest request, Long currentUserId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        com.smartgrc.backend.app.policy.entity.ReviewSchedule schedule = 
            reviewScheduleRepository.findByPolicyId(policyId).orElse(null);

        if (schedule == null) {
            schedule = com.smartgrc.backend.app.policy.entity.ReviewSchedule.builder()
                    .policy(policy)
                    .reviewFrequencyMonths(request.getReviewFrequencyMonths())
                    .lastReviewDate(request.getLastReviewDate())
                    .nextReviewDate(request.getNextReviewDate())
                    .reviewer(request.getReviewerId() != null ? 
                        userRepository.findById(request.getReviewerId())
                            .orElseThrow(() -> new IllegalArgumentException("Reviewer not found: " + request.getReviewerId())) : null)
                    .build();
        } else {
            schedule.setReviewFrequencyMonths(request.getReviewFrequencyMonths());
            schedule.setLastReviewDate(request.getLastReviewDate());
            schedule.setNextReviewDate(request.getNextReviewDate());
            if (request.getReviewerId() != null) {
                schedule.setReviewer(userRepository.findById(request.getReviewerId())
                    .orElseThrow(() -> new IllegalArgumentException("Reviewer not found: " + request.getReviewerId())));
            }
        }

        com.smartgrc.backend.app.policy.entity.ReviewSchedule saved = reviewScheduleRepository.save(schedule);
        return toReviewScheduleResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse getReviewSchedule(Long policyId) {
        com.smartgrc.backend.app.policy.entity.ReviewSchedule schedule = reviewScheduleRepository.findByPolicyId(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Review schedule not found for policy: " + policyId));
        return toReviewScheduleResponse(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse> getPoliciesDueForReview() {
        return reviewScheduleRepository.findDueForReview(java.time.LocalDate.now()).stream()
                .map(this::toReviewScheduleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse submitReview(
            Long policyId, com.smartgrc.backend.app.policy.dto.ReviewScheduleRequest request, Long currentUserId) {
        com.smartgrc.backend.app.policy.entity.ReviewSchedule schedule = reviewScheduleRepository.findByPolicyId(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Review schedule not found for policy: " + policyId));

        schedule.setReviewStatus("IN_PROGRESS");
        schedule.setLastReviewDate(java.time.LocalDate.now());
        schedule.setNextReviewDate(schedule.getNextReviewDate().plusMonths(schedule.getReviewFrequencyMonths()));

        com.smartgrc.backend.app.policy.entity.ReviewSchedule saved = reviewScheduleRepository.save(schedule);
        return toReviewScheduleResponse(saved);
    }

    @Override
    public com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse makeApprovalDecision(
            Long policyVersionId, com.smartgrc.backend.app.policy.dto.ApprovalDecisionRequest request, Long currentUserId) {
        PolicyVersion version = policyVersionRepository.findById(policyVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Policy version not found: " + policyVersionId));

        User approver = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + currentUserId));

        // UC-Y1, UC-Y3: Create approval decision
        com.smartgrc.backend.app.policy.entity.ApprovalDecision decision = 
            com.smartgrc.backend.app.policy.entity.ApprovalDecision.builder()
                .policyVersion(version)
                .approver(approver)
                .requestedBy(version.getPolicy().getOwner())
                .decision(request.getDecision())
                .comments(request.getComments())
                .approvalType(request.getApprovalType() != null ? request.getApprovalType() : "POLICY_PUBLICATION")
                .build();

        com.smartgrc.backend.app.policy.entity.ApprovalDecision saved = approvalDecisionRepository.save(decision);

        // UC-Y1: Update version status based on decision
        if (request.getDecision() == com.smartgrc.backend.app.policy.entity.ApprovalDecision.ApprovalDecisionType.APPROVE) {
            version.setStatus("APPROVED");
        } else if (request.getDecision() == com.smartgrc.backend.app.policy.entity.ApprovalDecision.ApprovalDecisionType.REJECT) {
            version.setStatus("DRAFT");
        } else if (request.getDecision() == com.smartgrc.backend.app.policy.entity.ApprovalDecision.ApprovalDecisionType.REQUEST_CHANGES) {
            version.setStatus("DRAFT");
        }
        version.setUpdatedAt(Instant.now());
        policyVersionRepository.save(version);

        return toApprovalDecisionResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse> getApprovalHistory(Long policyVersionId) {
        return approvalDecisionRepository.findByPolicyVersionIdOrderByDecisionDateDesc(policyVersionId).stream()
                .map(this::toApprovalDecisionResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse> getPendingApprovals(Long approverId) {
        return approvalDecisionRepository.findByApproverIdAndDecisionDateIsNull(approverId).stream()
                .map(this::toApprovalDecisionResponse)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------------
    // UC-Y4: Publish Policies to End Users
    // ----------------------------------------------------------------------

    @Override
    public com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse createAudienceRule(
            Long policyVersionId, com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleRequest request) {
        PolicyVersion version = policyVersionRepository.findById(policyVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Policy version not found: " + policyVersionId));

        com.smartgrc.backend.app.policy.entity.PolicyAudienceRule rule = 
            com.smartgrc.backend.app.policy.entity.PolicyAudienceRule.builder()
                .policyVersion(version)
                .ruleType(request.getRuleType())
                .businessUnitIds(request.getBusinessUnitIds() != null ? 
                    String.join(",", request.getBusinessUnitIds().stream().map(String::valueOf).collect(Collectors.toList())) : null)
                .userIds(request.getUserIds() != null ? 
                    String.join(",", request.getUserIds().stream().map(String::valueOf).collect(Collectors.toList())) : null)
                .build();

        // UC-Y4: Set allowed roles
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            for (Long roleId : request.getRoleIds()) {
                com.smartgrc.backend.app.user.entity.Role role = roleRepository.findById(roleId)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleId));
                rule.getAllowedRoles().add(role);
            }
        }

        com.smartgrc.backend.app.policy.entity.PolicyAudienceRule saved = audienceRuleRepository.save(rule);
        return toAudienceRuleResponse(saved);
    }

    @Override
    public com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse updateAudienceRule(
            Long ruleId, com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleRequest request) {
        com.smartgrc.backend.app.policy.entity.PolicyAudienceRule rule = audienceRuleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalArgumentException("Audience rule not found: " + ruleId));

        rule.setRuleType(request.getRuleType());
        rule.setBusinessUnitIds(request.getBusinessUnitIds() != null ? 
            String.join(",", request.getBusinessUnitIds().stream().map(String::valueOf).collect(Collectors.toList())) : null);
        rule.setUserIds(request.getUserIds() != null ? 
            String.join(",", request.getUserIds().stream().map(String::valueOf).collect(Collectors.toList())) : null);

        // Update roles
        rule.getAllowedRoles().clear();
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            for (Long roleId : request.getRoleIds()) {
                com.smartgrc.backend.app.user.entity.Role role = roleRepository.findById(roleId)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleId));
                rule.getAllowedRoles().add(role);
            }
        }

        com.smartgrc.backend.app.policy.entity.PolicyAudienceRule saved = audienceRuleRepository.save(rule);
        return toAudienceRuleResponse(saved);
    }

    @Override
    public void deleteAudienceRule(Long ruleId) {
        if (!audienceRuleRepository.existsById(ruleId)) {
            throw new IllegalArgumentException("Audience rule not found: " + ruleId);
        }
        audienceRuleRepository.deleteById(ruleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse> getAudienceRules(Long policyVersionId) {
        return audienceRuleRepository.findByPolicyVersionId(policyVersionId).stream()
                .map(this::toAudienceRuleResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> getPublishedPoliciesForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // UC-Y4: Get all published policies
        List<PolicyVersion> publishedVersions = policyVersionRepository.findByIsPublishedTrue();

        // UC-Y4: Filter by audience rules
        return publishedVersions.stream()
                .filter(version -> isUserAllowedToAccess(version, user))
                .map(this::toPolicyVersionDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void unpublishPolicy(Long policyVersionId, Long currentUserId) {
        PolicyVersion version = policyVersionRepository.findById(policyVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Policy version not found: " + policyVersionId));

        version.setIsPublished(false);
        version.setUpdatedAt(Instant.now());
        policyVersionRepository.save(version);
    }

    // ----------------------------------------------------------------------
    // UC-Y5: Policy Acknowledgement / Awareness
    // ----------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.policy.dto.PolicyVersionDTO> getPoliciesRequiringAcknowledgement(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Get all published policies that require acknowledgement
        List<PolicyVersion> publishedVersions = policyVersionRepository.findByIsPublishedTrue().stream()
                .filter(v -> Boolean.TRUE.equals(v.getRequiresAcknowledgement()))
                .filter(v -> isUserAllowedToAccess(v, user))
                .collect(Collectors.toList());

        // Filter out already acknowledged
        return publishedVersions.stream()
                .filter(v -> {
                    Optional<com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement> ack = 
                        acknowledgementRepository.findByPolicyVersionIdAndUserId(v.getId(), userId);
                    return ack.isEmpty() || ack.get().getAcknowledgedAt() == null;
                })
                .map(this::toPolicyVersionDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse getAcknowledgementStatus(Long policyVersionId, Long userId) {
        com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement acknowledgement = 
            acknowledgementRepository.findByPolicyVersionIdAndUserId(policyVersionId, userId)
                .orElse(null);

        if (acknowledgement == null) {
            return null; // Not acknowledged yet
        }

        return toAcknowledgementResponse(acknowledgement);
    }

    // ----------------------------------------------------------------------
    // Helper Methods
    // ----------------------------------------------------------------------

    private com.smartgrc.backend.app.policy.dto.PolicyVersionDTO toPolicyVersionDTO(PolicyVersion version) {
        // This is a simplified mapping - you may need to adjust based on your PolicyVersionDTO structure
        return com.smartgrc.backend.app.policy.dto.PolicyVersionDTO.builder()
                .id(version.getId())
                .policyId(version.getPolicy() != null ? version.getPolicy().getId() : null)
                .versionNumber(version.getVersionNumber())
                .code(version.getCode())
                .title(version.getTitle())
                .description(version.getDescription())
                .status(version.getStatus())
                .effectiveFrom(version.getEffectiveFrom())
                .effectiveTo(version.getEffectiveTo())
                .active(version.getActive())
                .content(version.getContent())
                .attachmentPaths(version.getAttachmentPaths())
                .requiresAcknowledgement(version.getRequiresAcknowledgement())
                .acknowledgementDeadlineDays(version.getAcknowledgementDeadlineDays())
                .isPublished(version.getIsPublished())
                .publishedAt(version.getPublishedAt())
                .publishedById(version.getPublishedBy() != null ? version.getPublishedBy().getId() : null)
                .isArchived(version.getIsArchived())
                .archivedAt(version.getArchivedAt())
                .isRetired(version.getIsRetired())
                .retiredAt(version.getRetiredAt())
                .minorChange(version.getMinorChange())
                .createdAt(version.getCreatedAt())
                .updatedAt(version.getUpdatedAt())
                .build();
    }

    private com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse toAcknowledgementResponse(
            com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement ack) {
        return com.smartgrc.backend.app.policy.dto.PolicyAcknowledgementResponse.builder()
                .id(ack.getId())
                .policyVersionId(ack.getPolicyVersion() != null ? ack.getPolicyVersion().getId() : null)
                .policyTitle(ack.getPolicyVersion() != null ? ack.getPolicyVersion().getTitle() : null)
                .policyVersionNumber(ack.getPolicyVersion() != null ? ack.getPolicyVersion().getVersionNumber() : null)
                .userId(ack.getUser() != null ? ack.getUser().getId() : null)
                .userUsername(ack.getUser() != null ? ack.getUser().getUsername() : null)
                .acknowledgedAt(ack.getAcknowledgedAt())
                .acknowledgedVersionNumber(ack.getAcknowledgedVersionNumber())
                .acknowledgementDeadline(ack.getAcknowledgementDeadline())
                .isOverdue(ack.getIsOverdue())
                .reminderSent(ack.getReminderSent())
                .lastReminderSentAt(ack.getLastReminderSentAt())
                .notes(ack.getNotes())
                .build();
    }

    private com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse toReviewScheduleResponse(
            com.smartgrc.backend.app.policy.entity.ReviewSchedule schedule) {
        return com.smartgrc.backend.app.policy.dto.ReviewScheduleResponse.builder()
                .id(schedule.getId())
                .policyId(schedule.getPolicy() != null ? schedule.getPolicy().getId() : null)
                .policyTitle(schedule.getPolicy() != null ? schedule.getPolicy().getTitle() : null)
                .reviewFrequencyMonths(schedule.getReviewFrequencyMonths())
                .lastReviewDate(schedule.getLastReviewDate())
                .nextReviewDate(schedule.getNextReviewDate())
                .reviewStatus(schedule.getReviewStatus())
                .reviewerId(schedule.getReviewer() != null ? schedule.getReviewer().getId() : null)
                .reviewerUsername(schedule.getReviewer() != null ? schedule.getReviewer().getUsername() : null)
                .isOverdue(schedule.getIsOverdue())
                .escalationSent(schedule.getEscalationSent())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build();
    }

    private com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse toApprovalDecisionResponse(
            com.smartgrc.backend.app.policy.entity.ApprovalDecision decision) {
        return com.smartgrc.backend.app.policy.dto.ApprovalDecisionResponse.builder()
                .id(decision.getId())
                .policyVersionId(decision.getPolicyVersion() != null ? decision.getPolicyVersion().getId() : null)
                .policyTitle(decision.getPolicyVersion() != null ? decision.getPolicyVersion().getTitle() : null)
                .policyVersionNumber(decision.getPolicyVersion() != null ? decision.getPolicyVersion().getVersionNumber() : null)
                .approverId(decision.getApprover() != null ? decision.getApprover().getId() : null)
                .approverUsername(decision.getApprover() != null ? decision.getApprover().getUsername() : null)
                .requestedById(decision.getRequestedBy() != null ? decision.getRequestedBy().getId() : null)
                .requestedByUsername(decision.getRequestedBy() != null ? decision.getRequestedBy().getUsername() : null)
                .decision(decision.getDecision())
                .comments(decision.getComments())
                .decisionDate(decision.getDecisionDate())
                .requestedAt(decision.getRequestedAt())
                .approvalType(decision.getApprovalType())
                .build();
    }

    private com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse toAudienceRuleResponse(
            com.smartgrc.backend.app.policy.entity.PolicyAudienceRule rule) {
        List<Long> roleIds = rule.getAllowedRoles().stream()
                .map(com.smartgrc.backend.app.user.entity.Role::getId)
                .collect(Collectors.toList());
        List<String> roleNames = rule.getAllowedRoles().stream()
                .map(com.smartgrc.backend.app.user.entity.Role::getName)
                .collect(Collectors.toList());

        List<Long> buIds = rule.getBusinessUnitIds() != null && !rule.getBusinessUnitIds().isEmpty() ?
            java.util.Arrays.stream(rule.getBusinessUnitIds().split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList()) : null;

        List<Long> uIds = rule.getUserIds() != null && !rule.getUserIds().isEmpty() ?
            java.util.Arrays.stream(rule.getUserIds().split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList()) : null;

        return com.smartgrc.backend.app.policy.dto.PolicyAudienceRuleResponse.builder()
                .id(rule.getId())
                .policyVersionId(rule.getPolicyVersion() != null ? rule.getPolicyVersion().getId() : null)
                .ruleType(rule.getRuleType())
                .allowedRoleIds(roleIds)
                .allowedRoleNames(roleNames)
                .businessUnitIds(buIds)
                .userIds(uIds)
                .isActive(rule.getIsActive())
                .createdAt(rule.getCreatedAt())
                .updatedAt(rule.getUpdatedAt())
                .build();
    }

    private com.smartgrc.backend.app.policy.dto.VersionDiffResponse toVersionDiffResponse(
            com.smartgrc.backend.app.policy.entity.VersionDiff diff) {
        return com.smartgrc.backend.app.policy.dto.VersionDiffResponse.builder()
                .id(diff.getId())
                .fromVersionId(diff.getFromVersion() != null ? diff.getFromVersion().getId() : null)
                .fromVersionNumber(diff.getFromVersion() != null ? diff.getFromVersion().getVersionNumber() : null)
                .toVersionId(diff.getToVersion() != null ? diff.getToVersion().getId() : null)
                .toVersionNumber(diff.getToVersion() != null ? diff.getToVersion().getVersionNumber() : null)
                .diffContent(diff.getDiffContent())
                .diffType(diff.getDiffType())
                .changeSummary(diff.getChangeSummary())
                .createdAt(diff.getCreatedAt())
                .build();
    }

    private void generateVersionDiff(PolicyVersion fromVersion, PolicyVersion toVersion) {
        // UC-Y2: Generate diff between versions
        String changeSummary = String.format("Version %d to %d: %s", 
                fromVersion.getVersionNumber(), 
                toVersion.getVersionNumber(),
                toVersion.getTitle());

        com.smartgrc.backend.app.policy.entity.VersionDiff diff = 
            com.smartgrc.backend.app.policy.entity.VersionDiff.builder()
                .fromVersion(fromVersion)
                .toVersion(toVersion)
                .changeSummary(changeSummary)
                .diffType("TEXT_DIFF")
                .diffContent(generateTextDiff(fromVersion.getContent(), toVersion.getContent()))
                .build();

        versionDiffRepository.save(diff);
    }

    private String generateTextDiff(String oldContent, String newContent) {
        // UC-Y2: Simple text diff generation (can be enhanced with proper diff library)
        if (oldContent == null) oldContent = "";
        if (newContent == null) newContent = "";
        
        // Simple implementation - in production, use a proper diff library
        return String.format("{\"old\": \"%s\", \"new\": \"%s\"}", 
                oldContent.replace("\"", "\\\""), 
                newContent.replace("\"", "\\\""));
    }

    private void createAcknowledgementRecords(PolicyVersion version) {
        // UC-Y1: Create acknowledgement records for all users who should acknowledge
        // This would typically be based on audience rules
        List<com.smartgrc.backend.app.policy.entity.PolicyAudienceRule> rules = 
            audienceRuleRepository.findByPolicyVersionIdAndIsActiveTrue(version.getId());

        java.time.LocalDate deadline = version.getAcknowledgementDeadlineDays() != null ?
            java.time.LocalDate.now().plusDays(version.getAcknowledgementDeadlineDays()) : null;

        // For each rule, create acknowledgement records for applicable users
        for (com.smartgrc.backend.app.policy.entity.PolicyAudienceRule rule : rules) {
            List<User> usersToNotify = getUsersForAudienceRule(rule);
            for (User user : usersToNotify) {
                com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement ack = 
                    com.smartgrc.backend.app.policy.entity.PolicyAcknowledgement.builder()
                        .policyVersion(version)
                        .user(user)
                        .acknowledgementDeadline(deadline)
                        .isOverdue(false)
                        .build();
                acknowledgementRepository.save(ack);
            }
        }
    }

    private List<User> getUsersForAudienceRule(com.smartgrc.backend.app.policy.entity.PolicyAudienceRule rule) {
        // UC-Y4: Get users based on audience rule
        List<User> users = new java.util.ArrayList<>();

        if ("ALL_USERS".equals(rule.getRuleType())) {
            users.addAll(userRepository.findAll());
        } else if ("ROLE_BASED".equals(rule.getRuleType()) && !rule.getAllowedRoles().isEmpty()) {
            // Get users with specified roles
            for (com.smartgrc.backend.app.user.entity.Role role : rule.getAllowedRoles()) {
                // Assuming User entity has roles relationship - adjust based on your model
                users.addAll(userRepository.findAll()); // Simplified - implement proper role-based filtering
            }
        } else if ("CUSTOM".equals(rule.getRuleType()) && rule.getUserIds() != null) {
            String[] userIdStrings = rule.getUserIds().split(",");
            for (String userIdStr : userIdStrings) {
                try {
                    Long userId = Long.parseLong(userIdStr.trim());
                    userRepository.findById(userId).ifPresent(users::add);
                } catch (NumberFormatException e) {
                    // Skip invalid IDs
                }
            }
        }

        return users;
    }

    private void sendPolicyPublicationNotifications(PolicyVersion version) {
        // UC-Y4: Send notifications to targeted users
        List<com.smartgrc.backend.app.policy.entity.PolicyAudienceRule> rules = 
            audienceRuleRepository.findByPolicyVersionIdAndIsActiveTrue(version.getId());

        for (com.smartgrc.backend.app.policy.entity.PolicyAudienceRule rule : rules) {
            List<User> usersToNotify = getUsersForAudienceRule(rule);
            for (User user : usersToNotify) {
                com.smartgrc.backend.app.policy.entity.PolicyNotification notification = 
                    com.smartgrc.backend.app.policy.entity.PolicyNotification.builder()
                        .policyVersion(version)
                        .recipient(user)
                        .notificationType("POLICY_PUBLISHED")
                        .subject(String.format("New Policy Published: %s", version.getTitle()))
                        .message(String.format("A new policy '%s' (Version %d) has been published and requires your attention.",
                                version.getTitle(), version.getVersionNumber()))
                        .build();
                notificationRepository.save(notification);
            }
        }
    }

    private boolean isUserAllowedToAccess(PolicyVersion version, User user) {
        // UC-Y4: Check if user is allowed to access based on audience rules
        List<com.smartgrc.backend.app.policy.entity.PolicyAudienceRule> rules = 
            audienceRuleRepository.findByPolicyVersionIdAndIsActiveTrue(version.getId());

        if (rules.isEmpty()) {
            return true; // No rules = accessible to all
        }

        for (com.smartgrc.backend.app.policy.entity.PolicyAudienceRule rule : rules) {
            if ("ALL_USERS".equals(rule.getRuleType())) {
                return true;
            }
            // Add more checks based on role, BU, etc.
        }

        return false; // Default: not accessible
    }

}
