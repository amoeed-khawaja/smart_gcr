package com.smartgrc.backend.app.audit.service;

import com.smartgrc.backend.app.audit.dto.*;
import com.smartgrc.backend.app.audit.entity.*;
import com.smartgrc.backend.app.audit.repository.AuditEvidenceRepository;
import com.smartgrc.backend.app.audit.repository.AuditFindingRepository;
import com.smartgrc.backend.app.audit.repository.AuditRepository;
import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.compliance.repository.ComplianceRequirementRepository;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.entity.ControlStandardMapping;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.control.repository.ControlStandardMappingRepository;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;
    private final AuditFindingRepository findingRepository;
    private final AuditEvidenceRepository evidenceRepository;

    private final UserRepository userRepository;
    private final ControlRepository controlRepository;
    private final ControlStandardMappingRepository controlStandardMappingRepository;
    private final ComplianceRequirementRepository complianceRequirementRepository;
    private final PolicyRepository policyRepository;
    private final RiskRepository riskRepository;

    // UC-U1, UC-U2, UC-U3, UC-U4, UC-U5: New repositories
    private final com.smartgrc.backend.app.audit.repository.AuditEngagementRepository engagementRepository;
    private final com.smartgrc.backend.app.audit.repository.AuditControlRepository auditControlRepository;
    private final com.smartgrc.backend.app.audit.repository.AuditTestRepository auditTestRepository;
    private final com.smartgrc.backend.app.audit.repository.ActionItemRepository actionItemRepository;
    private final com.smartgrc.backend.app.audit.repository.ActionStatusHistoryRepository actionStatusHistoryRepository;
    private final com.smartgrc.backend.app.audit.repository.AuditReportRepository auditReportRepository;
    private final com.smartgrc.backend.app.audit.repository.AuditReportArtifactRepository auditReportArtifactRepository;
    private final com.smartgrc.backend.app.program.repository.ProgramRepository programRepository;
    private final com.smartgrc.backend.app.standard.repository.StandardRepository standardRepository;
    
    // New repositories for enhancements
    private final com.smartgrc.backend.app.audit.repository.AuditScopeChangeRepository auditScopeChangeRepository;
    private final com.smartgrc.backend.app.audit.repository.ActionItemAlertRepository actionItemAlertRepository;
    private final com.smartgrc.backend.app.audit.repository.AuditReportTemplateRepository auditReportTemplateRepository;

    // --------------------------------------------------
    // AUDIT
    // --------------------------------------------------

    @Override
    public AuditResponse createAudit(AuditRequest request, Long currentUserId) {

        if (auditRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new IllegalArgumentException("Audit with this code already exists");
        }

        Audit audit = new Audit();
        mapToEntity(request, audit);
        audit.setCreatedBy(currentUserId);

        Audit saved = auditRepository.save(audit);
        return toResponse(saved);
    }

    @Override
    public AuditResponse updateAudit(Long id, AuditRequest request, Long currentUserId) {
        Audit audit = auditRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + id));

        mapToEntity(request, audit);
        audit.setUpdatedBy(currentUserId);

        Audit saved = auditRepository.save(audit);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditResponse getAudit(Long id) {
        Audit audit = auditRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + id));
        return toResponse(audit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditResponse> getAllAudits() {
        return auditRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAudit(Long id) {
        if (!auditRepository.existsById(id)) {
            throw new EntityNotFoundException("Audit not found: " + id);
        }

        auditRepository.deleteById(id);
    }

    // --------------------------------------------------
    // FINDINGS
    // --------------------------------------------------

    @Override
    public AuditFindingResponse addFinding(Long auditId, AuditFindingRequest request, Long currentUserId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        // UC-U1 Business Rule: High severity requires management review/sign-off
        if (request.getSeverity() != null && 
            (request.getSeverity() == FindingSeverity.HIGH || request.getSeverity() == FindingSeverity.CRITICAL)) {
            if (request.getReviewedById() == null) {
                throw new IllegalArgumentException(
                    "Management review required: Findings with HIGH or CRITICAL severity require management review/sign-off. " +
                    "Please assign a reviewer before saving."
                );
            }
        }

        AuditFinding finding = new AuditFinding();
        finding.setAudit(audit);
        mapFindingToEntity(request, finding);
        finding.setCreatedBy(currentUserId);

        // Set management review if provided
        if (request.getReviewedById() != null) {
            User reviewer = userRepository.findById(request.getReviewedById())
                    .orElseThrow(() -> new EntityNotFoundException("Reviewer not found: " + request.getReviewedById()));
            finding.setReviewedBy(reviewer);
            finding.setReviewedAt(java.time.Instant.now());
            finding.setReviewComments(request.getReviewComments());
        }

        AuditFinding saved = findingRepository.save(finding);

        return toFindingResponse(saved);
    }

    @Override
    public AuditFindingResponse updateFinding(Long auditId, Long findingId, AuditFindingRequest request, Long currentUserId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        AuditFinding finding = findingRepository.findById(findingId)
                .orElseThrow(() -> new EntityNotFoundException("Finding not found: " + findingId));

        if (!finding.getAudit().getId().equals(audit.getId())) {
            throw new IllegalArgumentException("Finding does not belong to this audit");
        }

        // UC-U1 Business Rule: High severity requires management review/sign-off
        FindingSeverity newSeverity = request.getSeverity() != null ? request.getSeverity() : finding.getSeverity();
        if (newSeverity == FindingSeverity.HIGH || newSeverity == FindingSeverity.CRITICAL) {
            // If severity is being set to HIGH/CRITICAL and no reviewer assigned, require it
            if (request.getReviewedById() == null && finding.getReviewedBy() == null) {
                throw new IllegalArgumentException(
                    "Management review required: Findings with HIGH or CRITICAL severity require management review/sign-off. " +
                    "Please assign a reviewer before saving."
                );
            }
        }

        mapFindingToEntity(request, finding);
        finding.setUpdatedBy(currentUserId);

        // Update management review if provided
        if (request.getReviewedById() != null) {
            User reviewer = userRepository.findById(request.getReviewedById())
                    .orElseThrow(() -> new EntityNotFoundException("Reviewer not found: " + request.getReviewedById()));
            finding.setReviewedBy(reviewer);
            finding.setReviewedAt(java.time.Instant.now());
            if (request.getReviewComments() != null) {
                finding.setReviewComments(request.getReviewComments());
            }
        }

        AuditFinding saved = findingRepository.save(finding);
        return toFindingResponse(saved);
    }

    @Override
    public void deleteFinding(Long auditId, Long findingId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        AuditFinding finding = findingRepository.findById(findingId)
                .orElseThrow(() -> new EntityNotFoundException("Finding not found: " + findingId));

        if (!finding.getAudit().getId().equals(audit.getId())) {
            throw new IllegalArgumentException("Finding does not belong to this audit");
        }

        findingRepository.delete(finding);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditFindingResponse> getFindings(Long auditId) {
        if (!auditRepository.existsById(auditId)) {
            throw new EntityNotFoundException("Audit not found: " + auditId);
        }

        return findingRepository.findByAuditId(auditId)
                .stream()
                .map(this::toFindingResponse)
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // EVIDENCE
    // --------------------------------------------------

    @Override
    public AuditEvidenceResponse addEvidence(Long findingId, AuditEvidenceRequest request, Long currentUserId) {
        AuditFinding finding = findingRepository.findById(findingId)
                .orElseThrow(() -> new EntityNotFoundException("Finding not found: " + findingId));

        AuditEvidence evidence = new AuditEvidence();
        evidence.setFinding(finding);
        mapEvidenceToEntity(request, evidence);
        evidence.setCreatedBy(currentUserId);

        AuditEvidence saved = evidenceRepository.save(evidence);
        return toEvidenceResponse(saved);
    }

    @Override
    public AuditEvidenceResponse updateEvidence(Long findingId, Long evidenceId, AuditEvidenceRequest request, Long currentUserId) {
        AuditFinding finding = findingRepository.findById(findingId)
                .orElseThrow(() -> new EntityNotFoundException("Finding not found: " + findingId));

        AuditEvidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new EntityNotFoundException("Evidence not found: " + evidenceId));

        if (!evidence.getFinding().getId().equals(finding.getId())) {
            throw new IllegalArgumentException("Evidence does not belong to this finding");
        }

        mapEvidenceToEntity(request, evidence);
        evidence.setUpdatedBy(currentUserId);

        AuditEvidence saved = evidenceRepository.save(evidence);
        return toEvidenceResponse(saved);
    }

    @Override
    public void deleteEvidence(Long findingId, Long evidenceId) {
        AuditFinding finding = findingRepository.findById(findingId)
                .orElseThrow(() -> new EntityNotFoundException("Finding not found: " + findingId));

        AuditEvidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new EntityNotFoundException("Evidence not found: " + evidenceId));

        if (!evidence.getFinding().getId().equals(finding.getId())) {
            throw new IllegalArgumentException("Evidence does not belong to this finding");
        }

        evidenceRepository.delete(evidence);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEvidenceResponse> getEvidence(Long findingId) {
        if (!findingRepository.existsById(findingId)) {
            throw new EntityNotFoundException("Finding not found: " + findingId);
        }

        return evidenceRepository.findByFindingId(findingId)
                .stream()
                .map(this::toEvidenceResponse)
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // SUMMARY / FILTER METHODS
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<MajorNcClauseSummaryDTO> getMajorOpenNcByClause() {
        List<AuditFinding> all = findingRepository.findAll();

        // Consider OPEN + IN_PROGRESS as "open"
        Set<FindingStatus> openStatuses = EnumSet.of(FindingStatus.OPEN, FindingStatus.IN_PROGRESS);

        Map<String, Long> grouped = all.stream()
                .filter(f -> f.getType() == NonconformityType.MAJOR)
                .filter(f -> openStatuses.contains(f.getStatus()))
                .collect(Collectors.groupingBy(
                        f -> Optional.ofNullable(f.getClauseRef()).orElse("UNSPECIFIED"),
                        Collectors.counting()
                ));

        return grouped.entrySet().stream()
                .map(e -> new MajorNcClauseSummaryDTO(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(MajorNcClauseSummaryDTO::getClauseRef))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MajorNcProgramSummaryDTO> getMajorOpenNcByProgram() {
        List<AuditFinding> all = findingRepository.findAll();
        Set<FindingStatus> openStatuses = EnumSet.of(FindingStatus.OPEN, FindingStatus.IN_PROGRESS);

        // programId -> [programName, count]
        Map<Long, ProgramAggregation> map = new HashMap<>();

        for (AuditFinding f : all) {
            if (f.getType() != NonconformityType.MAJOR || !openStatuses.contains(f.getStatus())) {
                continue;
            }

            Control control = f.getControl();
            if (control == null) continue;

            // Load mappings for this control (if not already)
            // Option 1: rely on control.getMappings() if mapped; Option 2: repository call.
            // We'll use repository to be safe.
            List<ControlStandardMapping> mappings =
                    controlStandardMappingRepository.findByControlId(control.getId());

            for (ControlStandardMapping m : mappings) {
                Program p = m.getProgram();
                if (p == null) continue;

                ProgramAggregation agg = map.computeIfAbsent(
                        p.getId(),
                        id -> new ProgramAggregation(p.getId(), p.getName())
                );
                agg.increment();
            }
        }

        return map.values().stream()
                .map(a -> new MajorNcProgramSummaryDTO(a.programId, a.programName, a.count))
                .sorted(Comparator.comparing(MajorNcProgramSummaryDTO::getProgramName,
                        Comparator.nullsLast(String::compareToIgnoreCase)))
                .collect(Collectors.toList());
    }

    @lombok.Data
    private static class ProgramAggregation {
        private final Long programId;
        private final String programName;
        private long count = 0L;

        public ProgramAggregation(Long programId, String programName) {
            this.programId = programId;
            this.programName = programName;
        }

        public void increment() {
            this.count++;
        }
    }

    // --------------------------------------------------
    // MAPPING HELPERS
    // --------------------------------------------------

    private void mapToEntity(AuditRequest request, Audit audit) {
        audit.setCode(request.getCode());
        audit.setTitle(request.getTitle());
        audit.setDescription(request.getDescription());
        audit.setType(request.getType());

        if (request.getStatus() != null) {
            audit.setStatus(request.getStatus());
        }

        audit.setScope(request.getScope());
        audit.setObjectives(request.getObjectives());
        audit.setCriteria(request.getCriteria());
        audit.setStandard(request.getStandard());

        audit.setPlannedStartDate(request.getPlannedStartDate());
        audit.setPlannedEndDate(request.getPlannedEndDate());
        audit.setActualStartDate(request.getActualStartDate());
        audit.setActualEndDate(request.getActualEndDate());

        // Lead auditor
        if (request.getLeadAuditorId() != null) {
            User lead = userRepository.findById(request.getLeadAuditorId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getLeadAuditorId()));
            audit.setLeadAuditor(lead);
        } else {
            audit.setLeadAuditor(null);
        }

        // Auditee owner
        if (request.getAuditeeOwnerId() != null) {
            User owner = userRepository.findById(request.getAuditeeOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getAuditeeOwnerId()));
            audit.setAuditeeOwner(owner);
        } else {
            audit.setAuditeeOwner(null);
        }

        // Team members
        audit.setTeamMembers(new HashSet<>());
        if (request.getTeamMemberIds() != null) {
            for (Long userId : request.getTeamMemberIds()) {
                User u = userRepository.findById(userId)
                        .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
                audit.getTeamMembers().add(u);
            }
        }
    }

    private AuditResponse toResponse(Audit audit) {
        return AuditResponse.builder()
                .id(audit.getId())
                .code(audit.getCode())
                .title(audit.getTitle())
                .description(audit.getDescription())
                .type(audit.getType())
                .status(audit.getStatus())
                .scope(audit.getScope())
                .objectives(audit.getObjectives())
                .criteria(audit.getCriteria())
                .standard(audit.getStandard())
                .plannedStartDate(audit.getPlannedStartDate())
                .plannedEndDate(audit.getPlannedEndDate())
                .actualStartDate(audit.getActualStartDate())
                .actualEndDate(audit.getActualEndDate())
                .leadAuditorId(audit.getLeadAuditor() != null ? audit.getLeadAuditor().getId() : null)
                .leadAuditorUsername(audit.getLeadAuditor() != null ? audit.getLeadAuditor().getUsername() : null)
                .auditeeOwnerId(audit.getAuditeeOwner() != null ? audit.getAuditeeOwner().getId() : null)
                .auditeeOwnerUsername(audit.getAuditeeOwner() != null ? audit.getAuditeeOwner().getUsername() : null)
                .teamMemberIds(
                        audit.getTeamMembers().stream()
                                .map(User::getId)
                                .collect(Collectors.toSet())
                )
                .teamMemberUsernames(
                        audit.getTeamMembers().stream()
                                .map(User::getUsername)
                                .collect(Collectors.toSet())
                )
                .findings(
                        findingRepository.findByAuditId(audit.getId()).stream()
                                .map(f -> AuditResponse.AuditFindingSummary.builder()
                                        .id(f.getId())
                                        .referenceCode(f.getReferenceCode())
                                        .clauseRef(f.getClauseRef())
                                        .type(f.getType().name())
                                        .status(f.getStatus().name())
                                        .statement(f.getStatement())
                                        .targetClosureDate(f.getTargetClosureDate())
                                        .actualClosureDate(f.getActualClosureDate())
                                        .build())
                                .collect(Collectors.toList())
                )
                .isLocked(audit.getIsLocked())
                .lockedAt(audit.getLockedAt())
                .lockedByUsername(audit.getLockedBy() != null ? audit.getLockedBy().getUsername() : null)
                .engagementId(audit.getEngagement() != null ? audit.getEngagement().getId() : null)
                .engagementName(audit.getEngagement() != null ? audit.getEngagement().getName() : null)
                .createdAt(audit.getCreatedAt())
                .updatedAt(audit.getUpdatedAt())
                .build();
    }

    private void mapFindingToEntity(AuditFindingRequest request, AuditFinding finding) {
        finding.setReferenceCode(request.getReferenceCode());
        finding.setClauseRef(request.getClauseRef());
        finding.setType(request.getType());

        if (request.getStatus() != null) {
            finding.setStatus(request.getStatus());
        }

        finding.setStatement(request.getStatement());
        finding.setRootCause(request.getRootCause());
        finding.setCorrectiveAction(request.getCorrectiveAction());
        finding.setCorrectiveActionPlan(request.getCorrectiveActionPlan());
        finding.setTargetClosureDate(request.getTargetClosureDate());
        finding.setActualClosureDate(request.getActualClosureDate());
        
        // UC-U1, UC-U3: New fields
        finding.setSeverity(request.getSeverity());
        finding.setRecommendation(request.getRecommendation());
        
        // UC-U3: Link to audit test
        if (request.getAuditTestId() != null) {
            AuditTest test = auditTestRepository.findById(request.getAuditTestId())
                    .orElseThrow(() -> new EntityNotFoundException("Audit test not found: " + request.getAuditTestId()));
            finding.setAuditTest(test);
        }

        // GRC links
        if (request.getControlId() != null) {
            Control control = controlRepository.findById(request.getControlId())
                    .orElseThrow(() -> new EntityNotFoundException("Control not found: " + request.getControlId()));
            finding.setControl(control);
        } else {
            finding.setControl(null);
        }

        if (request.getComplianceRequirementId() != null) {
            ComplianceRequirement cr = complianceRequirementRepository.findById(request.getComplianceRequirementId())
                    .orElseThrow(() -> new EntityNotFoundException("Compliance requirement not found: " + request.getComplianceRequirementId()));
            finding.setComplianceRequirement(cr);
        } else {
            finding.setComplianceRequirement(null);
        }

        if (request.getPolicyId() != null) {
            Policy policy = policyRepository.findById(request.getPolicyId())
                    .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + request.getPolicyId()));
            finding.setPolicy(policy);
        } else {
            finding.setPolicy(null);
        }

        if (request.getRiskId() != null) {
            Risk risk = riskRepository.findById(request.getRiskId())
                    .orElseThrow(() -> new EntityNotFoundException("Risk not found: " + request.getRiskId()));
            finding.setRisk(risk);
        } else {
            finding.setRisk(null);
        }
    }

    private AuditFindingResponse toFindingResponse(AuditFinding f) {
        return AuditFindingResponse.builder()
                .id(f.getId())
                .auditId(f.getAudit() != null ? f.getAudit().getId() : null)
                .referenceCode(f.getReferenceCode())
                .clauseRef(f.getClauseRef())
                .type(f.getType())
                .severity(f.getSeverity()) // UC-U1, UC-U3
                .status(f.getStatus())
                .statement(f.getStatement())
                .rootCause(f.getRootCause())
                .correctiveAction(f.getCorrectiveAction())
                .correctiveActionPlan(f.getCorrectiveActionPlan())
                .recommendation(f.getRecommendation()) // UC-U1
                .targetClosureDate(f.getTargetClosureDate())
                .actualClosureDate(f.getActualClosureDate())
                .controlId(f.getControl() != null ? f.getControl().getId() : null)
                .controlCode(f.getControl() != null ? f.getControl().getCode() : null)
                .complianceRequirementId(f.getComplianceRequirement() != null ? f.getComplianceRequirement().getId() : null)
                .complianceClauseCode(f.getComplianceRequirement() != null ? f.getComplianceRequirement().getClauseCode() : null)
                .policyId(f.getPolicy() != null ? f.getPolicy().getId() : null)
                .policyCode(f.getPolicy() != null ? f.getPolicy().getCode() : null)
                .riskId(f.getRisk() != null ? f.getRisk().getId() : null)
                .riskCode(f.getRisk() != null ? f.getRisk().getCode() : null)
                .auditTestId(f.getAuditTest() != null ? f.getAuditTest().getId() : null) // UC-U3
                .evidence(
                        evidenceRepository.findByFindingId(f.getId()).stream()
                                .map(e -> AuditFindingResponse.AuditEvidenceSummary.builder()
                                        .id(e.getId())
                                        .title(e.getTitle())
                                        .evidenceType(e.getEvidenceType())
                                        .location(e.getLocation())
                                        .build())
                                .collect(Collectors.toList())
                )
                .createdAt(f.getCreatedAt())
                .updatedAt(f.getUpdatedAt())
                .build();
    }

    private void mapEvidenceToEntity(AuditEvidenceRequest request, AuditEvidence evidence) {
        evidence.setTitle(request.getTitle());
        evidence.setDescription(request.getDescription());
        evidence.setEvidenceType(request.getEvidenceType());
        evidence.setLocation(request.getLocation());
        evidence.setReceivedDate(request.getReceivedDate());

        if (request.getProvidedByUserId() != null) {
            User u = userRepository.findById(request.getProvidedByUserId())
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + request.getProvidedByUserId()));
            evidence.setProvidedBy(u);
        } else {
            evidence.setProvidedBy(null);
        }
    }

    private AuditEvidenceResponse toEvidenceResponse(AuditEvidence e) {
        return AuditEvidenceResponse.builder()
                .id(e.getId())
                .findingId(e.getFinding() != null ? e.getFinding().getId() : null)
                .title(e.getTitle())
                .description(e.getDescription())
                .evidenceType(e.getEvidenceType())
                .location(e.getLocation())
                .receivedDate(e.getReceivedDate())
                .providedByUserId(e.getProvidedBy() != null ? e.getProvidedBy().getId() : null)
                .providedByUsername(e.getProvidedBy() != null ? e.getProvidedBy().getUsername() : null)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U2: Audit Engagement Management
    // ----------------------------------------------------------------------

    @Override
    public EngagementResponse createEngagement(EngagementRequest request, Long currentUserId) {
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new EntityNotFoundException("Owner not found: " + request.getOwnerId()));

        AuditEngagement engagement = AuditEngagement.builder()
                .name(request.getName())
                .description(request.getDescription())
                .scopeDescription(request.getScopeDescription())
                .owner(owner)
                .plannedStartDate(request.getPlannedStartDate())
                .plannedEndDate(request.getPlannedEndDate())
                .status(EngagementStatus.PLANNED)
                .build();
        engagement.setCreatedBy(currentUserId);

        if (request.getProgramId() != null) {
            Program program = programRepository.findById(request.getProgramId())
                    .orElseThrow(() -> new EntityNotFoundException("Program not found: " + request.getProgramId()));
            engagement.setProgram(program);
        }

        if (request.getStandardId() != null) {
            com.smartgrc.backend.app.standard.entity.Standard standard = standardRepository.findById(request.getStandardId())
                    .orElseThrow(() -> new EntityNotFoundException("Standard not found: " + request.getStandardId()));
            engagement.setStandard(standard);
        }

        if (request.getTeamMemberIds() != null && !request.getTeamMemberIds().isEmpty()) {
            Set<User> teamMembers = request.getTeamMemberIds().stream()
                    .map(id -> userRepository.findById(id)
                            .orElseThrow(() -> new EntityNotFoundException("User not found: " + id)))
                    .collect(Collectors.toSet());
            engagement.setTeamMembers(teamMembers);
        }

        AuditEngagement saved = engagementRepository.save(engagement);
        return toEngagementResponse(saved);
    }

    @Override
    public EngagementResponse updateEngagement(Long id, EngagementRequest request, Long currentUserId) {
        AuditEngagement engagement = engagementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Engagement not found: " + id));

        engagement.setName(request.getName());
        engagement.setDescription(request.getDescription());
        engagement.setScopeDescription(request.getScopeDescription());
        engagement.setPlannedStartDate(request.getPlannedStartDate());
        engagement.setPlannedEndDate(request.getPlannedEndDate());
        engagement.setUpdatedBy(currentUserId);

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Owner not found: " + request.getOwnerId()));
            engagement.setOwner(owner);
        }

        if (request.getProgramId() != null) {
            Program program = programRepository.findById(request.getProgramId())
                    .orElseThrow(() -> new EntityNotFoundException("Program not found: " + request.getProgramId()));
            engagement.setProgram(program);
        } else {
            engagement.setProgram(null);
        }

        if (request.getStandardId() != null) {
            com.smartgrc.backend.app.standard.entity.Standard standard = standardRepository.findById(request.getStandardId())
                    .orElseThrow(() -> new EntityNotFoundException("Standard not found: " + request.getStandardId()));
            engagement.setStandard(standard);
        } else {
            engagement.setStandard(null);
        }

        if (request.getTeamMemberIds() != null) {
            Set<User> teamMembers = request.getTeamMemberIds().stream()
                    .map(memberId -> userRepository.findById(memberId)
                            .orElseThrow(() -> new EntityNotFoundException("User not found: " + memberId)))
                    .collect(Collectors.toSet());
            engagement.setTeamMembers(teamMembers);
        }

        AuditEngagement saved = engagementRepository.save(engagement);
        return toEngagementResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EngagementResponse getEngagement(Long id) {
        AuditEngagement engagement = engagementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Engagement not found: " + id));
        return toEngagementResponse(engagement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EngagementResponse> getAllEngagements() {
        return engagementRepository.findAll().stream()
                .map(this::toEngagementResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteEngagement(Long id) {
        if (!engagementRepository.existsById(id)) {
            throw new EntityNotFoundException("Engagement not found: " + id);
        }
        engagementRepository.deleteById(id);
    }

    private EngagementResponse toEngagementResponse(AuditEngagement e) {
        return EngagementResponse.builder()
                .id(e.getId())
                .name(e.getName())
                .description(e.getDescription())
                .status(e.getStatus())
                .programId(e.getProgram() != null ? e.getProgram().getId() : null)
                .programName(e.getProgram() != null ? e.getProgram().getName() : null)
                .standardId(e.getStandard() != null ? e.getStandard().getId() : null)
                .standardName(e.getStandard() != null ? e.getStandard().getName() : null)
                .scopeDescription(e.getScopeDescription())
                .ownerId(e.getOwner() != null ? e.getOwner().getId() : null)
                .ownerUsername(e.getOwner() != null ? e.getOwner().getUsername() : null)
                .plannedStartDate(e.getPlannedStartDate())
                .plannedEndDate(e.getPlannedEndDate())
                .actualStartDate(e.getActualStartDate())
                .actualEndDate(e.getActualEndDate())
                .teamMemberIds(e.getTeamMembers() != null ? e.getTeamMembers().stream()
                        .map(User::getId).collect(Collectors.toSet()) : Collections.emptySet())
                .teamMemberUsernames(e.getTeamMembers() != null ? e.getTeamMembers().stream()
                        .map(User::getUsername).collect(Collectors.toSet()) : Collections.emptySet())
                .controlIds(Collections.emptyList()) // TODO: Add if needed
                .controlCodes(Collections.emptyList()) // TODO: Add if needed
                .auditId(e.getAudit() != null ? e.getAudit().getId() : null)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U1: Audit Control Management
    // ----------------------------------------------------------------------

    @Override
    public void addControlToAudit(Long auditId, Long controlId, String testObjective) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));
        Control control = controlRepository.findById(controlId)
                .orElseThrow(() -> new EntityNotFoundException("Control not found: " + controlId));

        // Check if already added
        if (auditControlRepository.existsByAuditIdAndControlId(auditId, controlId)) {
            throw new IllegalArgumentException("Control already added to this audit");
        }

        // UC-U1 Business Rule: Independence check - auditor ≠ control owner for sensitive areas
        if (audit.getLeadAuditor() != null && control.getOwner() != null) {
            if (audit.getLeadAuditor().getId().equals(control.getOwner().getId())) {
                throw new IllegalArgumentException(
                    "Independence violation: Lead auditor cannot be the same as control owner. " +
                    "Auditor: " + audit.getLeadAuditor().getUsername() + ", " +
                    "Control Owner: " + control.getOwner().getUsername()
                );
            }
        }

        AuditControl auditControl = AuditControl.builder()
                .audit(audit)
                .control(control)
                .testObjective(testObjective)
                .build();

        auditControlRepository.save(auditControl);
    }

    @Override
    public void removeControlFromAudit(Long auditId, Long controlId) {
        AuditControl auditControl = auditControlRepository.findByAuditIdAndControlId(auditId, controlId)
                .orElseThrow(() -> new EntityNotFoundException("Control not found in audit"));
        auditControlRepository.delete(auditControl);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.audit.dto.AuditControlResponse> getAuditControls(Long auditId) {
        return auditControlRepository.findByAuditId(auditId).stream()
                .map(this::toAuditControlResponse)
                .collect(Collectors.toList());
    }

    private com.smartgrc.backend.app.audit.dto.AuditControlResponse toAuditControlResponse(AuditControl ac) {
        return com.smartgrc.backend.app.audit.dto.AuditControlResponse.builder()
                .id(ac.getId())
                .auditId(ac.getAudit() != null ? ac.getAudit().getId() : null)
                .controlId(ac.getControl() != null ? ac.getControl().getId() : null)
                .controlCode(ac.getControl() != null ? ac.getControl().getCode() : null)
                .controlName(ac.getControl() != null ? ac.getControl().getName() : null)
                .testObjective(ac.getTestObjective())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U3: Audit Test Management
    // ----------------------------------------------------------------------

    @Override
    public AuditTestResponse createTest(Long auditControlId, AuditTestRequest request, Long currentUserId) {
        AuditControl auditControl = auditControlRepository.findById(auditControlId)
                .orElseThrow(() -> new EntityNotFoundException("Audit control not found: " + auditControlId));

        AuditTest test = AuditTest.builder()
                .auditControl(auditControl)
                .testName(request.getTestName())
                .testProcedure(request.getTestProcedure())
                .sampleSize(request.getSampleSize())
                .testResult(request.getTestResult())
                .testResultDetails(request.getTestResultDetails())
                .evidence(request.getEvidence())
                .evidenceUnavailable(request.getEvidenceUnavailable() != null ? request.getEvidenceUnavailable() : false)
                .followUpNotes(request.getFollowUpNotes())
                .build();
        test.setCreatedBy(currentUserId);

        AuditTest saved = auditTestRepository.save(test);
        return toAuditTestResponse(saved);
    }

    @Override
    public AuditTestResponse updateTest(Long testId, AuditTestRequest request, Long currentUserId) {
        AuditTest test = auditTestRepository.findById(testId)
                .orElseThrow(() -> new EntityNotFoundException("Audit test not found: " + testId));

        test.setTestName(request.getTestName());
        test.setTestProcedure(request.getTestProcedure());
        test.setSampleSize(request.getSampleSize());
        test.setTestResult(request.getTestResult());
        test.setTestResultDetails(request.getTestResultDetails());
        test.setEvidence(request.getEvidence());
        if (request.getEvidenceUnavailable() != null) {
            test.setEvidenceUnavailable(request.getEvidenceUnavailable());
        }
        test.setFollowUpNotes(request.getFollowUpNotes());
        test.setUpdatedBy(currentUserId);

        AuditTest saved = auditTestRepository.save(test);
        return toAuditTestResponse(saved);
    }

    @Override
    public void deleteTest(Long testId) {
        if (!auditTestRepository.existsById(testId)) {
            throw new EntityNotFoundException("Audit test not found: " + testId);
        }
        auditTestRepository.deleteById(testId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditTestResponse> getTestsByAuditControl(Long auditControlId) {
        return auditTestRepository.findByAuditControlId(auditControlId).stream()
                .map(this::toAuditTestResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditTestResponse> getTestsByAudit(Long auditId) {
        return auditTestRepository.findByAuditId(auditId).stream()
                .map(this::toAuditTestResponse)
                .collect(Collectors.toList());
    }

    private AuditTestResponse toAuditTestResponse(AuditTest t) {
        return AuditTestResponse.builder()
                .id(t.getId())
                .auditControlId(t.getAuditControl() != null ? t.getAuditControl().getId() : null)
                .controlId(t.getAuditControl() != null && t.getAuditControl().getControl() != null
                        ? t.getAuditControl().getControl().getId() : null)
                .controlCode(t.getAuditControl() != null && t.getAuditControl().getControl() != null
                        ? t.getAuditControl().getControl().getCode() : null)
                .controlName(t.getAuditControl() != null && t.getAuditControl().getControl() != null
                        ? t.getAuditControl().getControl().getName() : null)
                .testName(t.getTestName())
                .testProcedure(t.getTestProcedure())
                .sampleSize(t.getSampleSize())
                .testResult(t.getTestResult())
                .testResultDetails(t.getTestResultDetails())
                .evidence(t.getEvidence())
                .evidenceUnavailable(t.getEvidenceUnavailable())
                .followUpNotes(t.getFollowUpNotes())
                .testedById(t.getTestedBy() != null ? t.getTestedBy().getId() : null)
                .testedByUsername(t.getTestedBy() != null ? t.getTestedBy().getUsername() : null)
                .testedAt(t.getTestedAt())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U1: Lock Audit Results
    // ----------------------------------------------------------------------

    @Override
    public AuditResponse lockAudit(Long auditId, Long currentUserId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        if (audit.getIsLocked() != null && audit.getIsLocked()) {
            throw new IllegalStateException("Audit is already locked");
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));

        audit.setIsLocked(true);
        audit.setLockedAt(java.time.Instant.now());
        audit.setLockedBy(user);

        Audit saved = auditRepository.save(audit);
        return toResponse(saved);
    }

    @Override
    public AuditResponse unlockAudit(Long auditId, Long currentUserId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        if (audit.getIsLocked() == null || !audit.getIsLocked()) {
            throw new IllegalStateException("Audit is not locked");
        }

        audit.setIsLocked(false);
        audit.setLockedAt(null);
        audit.setLockedBy(null);

        Audit saved = auditRepository.save(audit);
        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    // UC-U4: Action Item Management
    // ----------------------------------------------------------------------

    @Override
    public ActionItemResponse createActionItem(Long findingId, ActionItemRequest request, Long currentUserId) {
        AuditFinding finding = findingRepository.findById(findingId)
                .orElseThrow(() -> new EntityNotFoundException("Finding not found: " + findingId));

        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new EntityNotFoundException("Owner not found: " + request.getOwnerId()));

        ActionItem actionItem = ActionItem.builder()
                .finding(finding)
                .title(request.getTitle())
                .description(request.getDescription())
                .owner(owner)
                .dueDate(request.getDueDate())
                .status(ActionStatus.OPEN)
                .progressPercentage(0)
                .build();
        actionItem.setCreatedBy(currentUserId);

        ActionItem saved = actionItemRepository.save(actionItem);

        // Record initial status history
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));
        ActionStatusHistory history = ActionStatusHistory.builder()
                .actionItem(saved)
                .newStatus(ActionStatus.OPEN)
                .newProgress(0)
                .notes("Action item created")
                .changedBy(user)
                .changedAt(java.time.Instant.now())
                .build();
        actionStatusHistoryRepository.save(history);

        return toActionItemResponse(saved);
    }

    @Override
    public ActionItemResponse updateActionItem(Long actionId, ActionItemRequest request, Long currentUserId) {
        ActionItem actionItem = actionItemRepository.findById(actionId)
                .orElseThrow(() -> new EntityNotFoundException("Action item not found: " + actionId));

        actionItem.setTitle(request.getTitle());
        actionItem.setDescription(request.getDescription());
        actionItem.setDueDate(request.getDueDate());
        actionItem.setUpdatedBy(currentUserId);

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Owner not found: " + request.getOwnerId()));
            actionItem.setOwner(owner);
        }

        ActionItem saved = actionItemRepository.save(actionItem);
        return toActionItemResponse(saved);
    }

    @Override
    public ActionItemResponse updateActionStatus(Long actionId, com.smartgrc.backend.app.audit.entity.ActionStatus status,
                                                 Integer progressPercentage, String notes, Long currentUserId) {
        ActionItem actionItem = actionItemRepository.findById(actionId)
                .orElseThrow(() -> new EntityNotFoundException("Action item not found: " + actionId));

        ActionStatus oldStatus = actionItem.getStatus();
        Integer oldProgress = actionItem.getProgressPercentage();

        actionItem.setStatus(status);
        if (progressPercentage != null) {
            actionItem.setProgressPercentage(progressPercentage);
        }
        actionItem.setUpdatedBy(currentUserId);

        ActionItem saved = actionItemRepository.save(actionItem);

        // Record status history if changed
        if (!oldStatus.equals(status) || (oldProgress != null && !oldProgress.equals(progressPercentage))) {
            User user = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));

            ActionStatusHistory history = ActionStatusHistory.builder()
                    .actionItem(saved)
                    .previousStatus(oldStatus)
                    .newStatus(status)
                    .previousProgress(oldProgress)
                    .newProgress(progressPercentage != null ? progressPercentage : saved.getProgressPercentage())
                    .notes(notes)
                    .changedBy(user)
                    .changedAt(java.time.Instant.now())
                    .build();
            actionStatusHistoryRepository.save(history);
        }

        return toActionItemResponse(saved);
    }

    @Override
    public ActionItemResponse verifyActionItem(Long actionId, Long currentUserId) {
        ActionItem actionItem = actionItemRepository.findById(actionId)
                .orElseThrow(() -> new EntityNotFoundException("Action item not found: " + actionId));

        User verifier = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));

        actionItem.setVerifiedBy(verifier);
        actionItem.setVerifiedAt(java.time.Instant.now());
        actionItem.setUpdatedBy(currentUserId);

        if (actionItem.getStatus() != ActionStatus.CLOSED) {
            ActionStatus oldStatus = actionItem.getStatus();
            actionItem.setStatus(ActionStatus.CLOSED);
            actionItem.setProgressPercentage(100);

            // Record status history
            ActionStatusHistory history = ActionStatusHistory.builder()
                    .actionItem(actionItem)
                    .previousStatus(oldStatus)
                    .newStatus(ActionStatus.CLOSED)
                    .previousProgress(actionItem.getProgressPercentage())
                    .newProgress(100)
                    .notes("Action item verified and closed")
                    .changedBy(verifier)
                    .changedAt(java.time.Instant.now())
                    .build();
            actionStatusHistoryRepository.save(history);
        }

        ActionItem saved = actionItemRepository.save(actionItem);
        return toActionItemResponse(saved);
    }

    @Override
    public void deleteActionItem(Long actionId) {
        if (!actionItemRepository.existsById(actionId)) {
            throw new EntityNotFoundException("Action item not found: " + actionId);
        }
        actionItemRepository.deleteById(actionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActionItemResponse> getActionItemsByFinding(Long findingId) {
        return actionItemRepository.findByFindingId(findingId).stream()
                .map(this::toActionItemResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActionItemResponse> getActionItemsByAudit(Long auditId) {
        return actionItemRepository.findByAuditId(auditId).stream()
                .map(this::toActionItemResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActionItemResponse> getOverdueActionItems() {
        return actionItemRepository.findOverdueActionItems().stream()
                .map(this::toActionItemResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.audit.dto.ActionStatusHistoryResponse> getActionStatusHistory(Long actionId) {
        return actionStatusHistoryRepository.findByActionItemIdOrderByChangedAtDesc(actionId).stream()
                .map(this::toActionStatusHistoryResponse)
                .collect(Collectors.toList());
    }

    private ActionItemResponse toActionItemResponse(ActionItem ai) {
        boolean isOverdue = ai.getDueDate() != null && 
                ai.getDueDate().isBefore(java.time.LocalDate.now()) && 
                ai.getStatus() != ActionStatus.CLOSED;
        
        return ActionItemResponse.builder()
                .id(ai.getId())
                .findingId(ai.getFinding() != null ? ai.getFinding().getId() : null)
                .findingReferenceCode(ai.getFinding() != null ? ai.getFinding().getReferenceCode() : null)
                .title(ai.getTitle())
                .description(ai.getDescription())
                .ownerId(ai.getOwner() != null ? ai.getOwner().getId() : null)
                .ownerUsername(ai.getOwner() != null ? ai.getOwner().getUsername() : null)
                .dueDate(ai.getDueDate())
                .completedDate(ai.getCompletedDate())
                .status(ai.getStatus())
                .progressPercentage(ai.getProgressPercentage())
                .progressNotes(ai.getProgressNotes())
                .projectReference(ai.getProjectReference())
                .requiresVerification(ai.getRequiresVerification())
                .verifiedById(ai.getVerifiedBy() != null ? ai.getVerifiedBy().getId() : null)
                .verifiedByUsername(ai.getVerifiedBy() != null ? ai.getVerifiedBy().getUsername() : null)
                .verifiedAt(ai.getVerifiedAt())
                .isOverdue(isOverdue)
                .createdAt(ai.getCreatedAt())
                .updatedAt(ai.getUpdatedAt())
                .build();
    }

    private com.smartgrc.backend.app.audit.dto.ActionStatusHistoryResponse toActionStatusHistoryResponse(ActionStatusHistory h) {
        return com.smartgrc.backend.app.audit.dto.ActionStatusHistoryResponse.builder()
                .id(h.getId())
                .actionItemId(h.getActionItem() != null ? h.getActionItem().getId() : null)
                .previousStatus(h.getPreviousStatus())
                .newStatus(h.getNewStatus())
                .previousProgress(h.getPreviousProgress())
                .newProgress(h.getNewProgress())
                .notes(h.getNotes())
                .changedByUsername(h.getChangedBy() != null ? h.getChangedBy().getUsername() : null)
                .changedAt(h.getChangedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U5: Audit Report Generation
    // ----------------------------------------------------------------------

    @Override
    public AuditReportResponse generateReport(Long auditId, AuditReportRequest request, Long currentUserId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        User requestedBy = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));

        AuditReport report = AuditReport.builder()
                .audit(audit)
                .reportType(request.getReportType())
                .name(request.getName())
                .status(com.smartgrc.backend.app.audit.entity.ReportStatus.DRAFT)
                .generatedBy(requestedBy)
                .generatedAt(java.time.Instant.now())
                .build();
        report.setCreatedBy(currentUserId);

        AuditReport saved = auditReportRepository.save(report);
        return toAuditReportResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditReportResponse getReport(Long reportId) {
        AuditReport report = auditReportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + reportId));
        return toAuditReportResponse(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditReportResponse> getReportsByAudit(Long auditId) {
        return auditReportRepository.findByAuditId(auditId).stream()
                .map(this::toAuditReportResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void publishReport(Long reportId, Long currentUserId) {
        AuditReport report = auditReportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + reportId));

        report.setStatus(com.smartgrc.backend.app.audit.entity.ReportStatus.PUBLISHED);
        report.setPublishedBy(userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId)));
        report.setPublishedAt(java.time.Instant.now());
        report.setUpdatedBy(currentUserId);

        auditReportRepository.save(report);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadReportArtifact(Long reportId) {
        AuditReport report = auditReportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("Report not found: " + reportId));

        if (report.getArtifact() == null) {
            throw new IllegalStateException("Report artifact not available");
        }

        try {
            java.nio.file.Path filePath = java.nio.file.Paths.get(report.getArtifact().getFilePath());
            return java.nio.file.Files.readAllBytes(filePath);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to read report file", e);
        }
    }

    private AuditReportResponse toAuditReportResponse(AuditReport r) {
        return AuditReportResponse.builder()
                .id(r.getId())
                .auditId(r.getAudit() != null ? r.getAudit().getId() : null)
                .auditCode(r.getAudit() != null ? r.getAudit().getCode() : null)
                .auditTitle(r.getAudit() != null ? r.getAudit().getTitle() : null)
                .name(r.getName())
                .reportType(r.getReportType())
                .status(r.getStatus())
                .summary(r.getSummary())
                .generatedById(r.getGeneratedBy() != null ? r.getGeneratedBy().getId() : null)
                .generatedByUsername(r.getGeneratedBy() != null ? r.getGeneratedBy().getUsername() : null)
                .generatedAt(r.getGeneratedAt())
                .publishedById(r.getPublishedBy() != null ? r.getPublishedBy().getId() : null)
                .publishedByUsername(r.getPublishedBy() != null ? r.getPublishedBy().getUsername() : null)
                .publishedAt(r.getPublishedAt())
                .artifactId(r.getArtifact() != null ? r.getArtifact().getId() : null)
                .artifactFileName(r.getArtifact() != null ? r.getArtifact().getFileName() : null)
                .artifactFilePath(r.getArtifact() != null ? r.getArtifact().getFilePath() : null)
                .artifactFileSize(r.getArtifact() != null ? r.getArtifact().getFileSize() : null)
                .artifactMimeType(r.getArtifact() != null ? r.getArtifact().getMimeType() : null)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U1: Scope Change Approval Workflow
    // ----------------------------------------------------------------------

    @Override
    public AuditScopeChangeResponse requestScopeChange(Long auditId, AuditScopeChangeRequest request, Long currentUserId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        if (audit.getIsLocked()) {
            throw new IllegalStateException("Cannot request scope change for locked audit");
        }

        User approver = userRepository.findById(request.getApproverId())
                .orElseThrow(() -> new EntityNotFoundException("Approver not found: " + request.getApproverId()));

        User requester = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));

        AuditScopeChange scopeChange = AuditScopeChange.builder()
                .audit(audit)
                .originalScope(audit.getScope() != null ? audit.getScope() : "")
                .proposedScope(request.getProposedScope())
                .justification(request.getJustification())
                .requestedBy(requester)
                .approver(approver)
                .status(AuditScopeChange.ScopeChangeStatus.PENDING)
                .requestedAt(java.time.Instant.now())
                .dueDate(java.time.Instant.now().plusSeconds(7 * 24 * 60 * 60)) // 7 days from now
                .build();
        scopeChange.setCreatedBy(currentUserId);

        AuditScopeChange saved = auditScopeChangeRepository.save(scopeChange);
        return toScopeChangeResponse(saved);
    }

    @Override
    public AuditScopeChangeResponse approveScopeChange(Long scopeChangeId, ScopeChangeApprovalRequest request, Long currentUserId) {
        AuditScopeChange scopeChange = auditScopeChangeRepository.findById(scopeChangeId)
                .orElseThrow(() -> new EntityNotFoundException("Scope change request not found: " + scopeChangeId));

        if (scopeChange.getStatus() != AuditScopeChange.ScopeChangeStatus.PENDING) {
            throw new IllegalStateException("Scope change request is not pending");
        }

        User approver = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));

        if (!scopeChange.getApprover().getId().equals(approver.getId())) {
            throw new IllegalArgumentException("Only the assigned approver can approve this scope change");
        }

        scopeChange.setDecision(request.getDecision());
        scopeChange.setDecisionComments(request.getComments());
        scopeChange.setDecisionDate(java.time.Instant.now());
        scopeChange.setUpdatedBy(currentUserId);

        if (request.getDecision() == AuditScopeChange.ScopeChangeDecision.APPROVE) {
            scopeChange.setStatus(AuditScopeChange.ScopeChangeStatus.APPROVED);
            // Apply scope change to audit
            scopeChange.getAudit().setScope(scopeChange.getProposedScope());
            auditRepository.save(scopeChange.getAudit());
        } else if (request.getDecision() == AuditScopeChange.ScopeChangeDecision.REJECT) {
            scopeChange.setStatus(AuditScopeChange.ScopeChangeStatus.REJECTED);
        } else if (request.getDecision() == AuditScopeChange.ScopeChangeDecision.REQUEST_CHANGES) {
            scopeChange.setStatus(AuditScopeChange.ScopeChangeStatus.CHANGES_REQUESTED);
        }

        AuditScopeChange saved = auditScopeChangeRepository.save(scopeChange);
        return toScopeChangeResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditScopeChangeResponse> getScopeChanges(Long auditId) {
        return auditScopeChangeRepository.findByAuditIdOrderByRequestedAtDesc(auditId).stream()
                .map(this::toScopeChangeResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditScopeChangeResponse> getPendingScopeChanges(Long approverId) {
        return auditScopeChangeRepository.findByApproverIdAndStatus(approverId, AuditScopeChange.ScopeChangeStatus.PENDING).stream()
                .map(this::toScopeChangeResponse)
                .collect(Collectors.toList());
    }

    private AuditScopeChangeResponse toScopeChangeResponse(AuditScopeChange sc) {
        return AuditScopeChangeResponse.builder()
                .id(sc.getId())
                .auditId(sc.getAudit() != null ? sc.getAudit().getId() : null)
                .auditCode(sc.getAudit() != null ? sc.getAudit().getCode() : null)
                .auditTitle(sc.getAudit() != null ? sc.getAudit().getTitle() : null)
                .originalScope(sc.getOriginalScope())
                .proposedScope(sc.getProposedScope())
                .justification(sc.getJustification())
                .requestedById(sc.getRequestedBy() != null ? sc.getRequestedBy().getId() : null)
                .requestedByUsername(sc.getRequestedBy() != null ? sc.getRequestedBy().getUsername() : null)
                .approverId(sc.getApprover() != null ? sc.getApprover().getId() : null)
                .approverUsername(sc.getApprover() != null ? sc.getApprover().getUsername() : null)
                .status(sc.getStatus())
                .decision(sc.getDecision())
                .decisionComments(sc.getDecisionComments())
                .requestedAt(sc.getRequestedAt())
                .decisionDate(sc.getDecisionDate())
                .dueDate(sc.getDueDate())
                .createdAt(sc.getCreatedAt())
                .updatedAt(sc.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U1: Reopen Audit Functionality
    // ----------------------------------------------------------------------

    @Override
    public AuditResponse reopenAudit(Long auditId, String reason, Long currentUserId) {
        Audit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new EntityNotFoundException("Audit not found: " + auditId));

        if (!audit.getIsLocked()) {
            throw new IllegalStateException("Audit is not locked, cannot reopen");
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + currentUserId));

        audit.setIsLocked(false);
        audit.setIsReopened(true);
        audit.setReopenedAt(java.time.Instant.now());
        audit.setReopenedBy(user);
        audit.setReopenReason(reason);
        audit.setUpdatedBy(currentUserId);

        Audit saved = auditRepository.save(audit);
        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    // UC-U3: Evidence Validation
    // ----------------------------------------------------------------------

    @Override
    public AuditEvidenceResponse validateEvidence(Long evidenceId, Long fileSize, String fileType, String fileName) {
        AuditEvidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new EntityNotFoundException("Evidence not found: " + evidenceId));

        // Validation rules
        final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50 MB
        final Set<String> ALLOWED_FILE_TYPES = Set.of(
                "application/pdf", "image/jpeg", "image/png", "image/gif",
                "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "text/plain", "text/csv"
        );

        evidence.setFileSize(fileSize);
        evidence.setFileType(fileType);
        evidence.setFileName(fileName);

        if (fileSize != null && fileSize > MAX_FILE_SIZE) {
            evidence.setValidationStatus("INVALID");
            evidence.setValidationError("File size exceeds maximum allowed size of 50 MB");
        } else if (fileType != null && !ALLOWED_FILE_TYPES.contains(fileType.toLowerCase())) {
            evidence.setValidationStatus("INVALID");
            evidence.setValidationError("File type not allowed. Allowed types: PDF, Images, Excel, Word, Text, CSV");
        } else {
            evidence.setValidationStatus("VALID");
            evidence.setValidationError(null);
        }

        AuditEvidence saved = evidenceRepository.save(evidence);
        return toEvidenceResponse(saved);
    }

    // ----------------------------------------------------------------------
    // UC-U4: Automated Overdue Alerts
    // ----------------------------------------------------------------------

    @Override
    public void generateOverdueAlerts() {
        List<ActionItem> overdueItems = actionItemRepository.findOverdueActionItems();
        
        for (ActionItem item : overdueItems) {
            // Check if alert already exists
            List<ActionItemAlert> existingAlerts = actionItemAlertRepository.findByActionItemIdOrderByTriggeredAtDesc(item.getId());
            boolean hasActiveOverdueAlert = existingAlerts.stream()
                    .anyMatch(a -> a.getAlertType() == ActionItemAlert.AlertType.OVERDUE 
                            && a.getStatus() == ActionItemAlert.AlertStatus.ACTIVE);

            if (!hasActiveOverdueAlert && item.getOwner() != null) {
                ActionItemAlert alert = ActionItemAlert.builder()
                        .actionItem(item)
                        .alertType(ActionItemAlert.AlertType.OVERDUE)
                        .message(String.format("Action item '%s' is overdue. Due date: %s", 
                                item.getTitle(), item.getDueDate()))
                        .status(ActionItemAlert.AlertStatus.ACTIVE)
                        .recipient(item.getOwner())
                        .triggeredAt(java.time.Instant.now())
                        .build();
                actionItemAlertRepository.save(alert);
            }

            // Check for approaching due date (7 days before)
            if (item.getDueDate() != null && item.getOwner() != null) {
                java.time.LocalDate sevenDaysFromNow = java.time.LocalDate.now().plusDays(7);
                if (item.getDueDate().isBefore(sevenDaysFromNow) && item.getDueDate().isAfter(java.time.LocalDate.now())) {
                    boolean hasApproachingAlert = existingAlerts.stream()
                            .anyMatch(a -> a.getAlertType() == ActionItemAlert.AlertType.APPROACHING_DUE_DATE 
                                    && a.getStatus() == ActionItemAlert.AlertStatus.ACTIVE);

                    if (!hasApproachingAlert) {
                        ActionItemAlert alert = ActionItemAlert.builder()
                                .actionItem(item)
                                .alertType(ActionItemAlert.AlertType.APPROACHING_DUE_DATE)
                                .message(String.format("Action item '%s' is due in 7 days. Due date: %s", 
                                        item.getTitle(), item.getDueDate()))
                                .status(ActionItemAlert.AlertStatus.ACTIVE)
                                .recipient(item.getOwner())
                                .triggeredAt(java.time.Instant.now())
                                .build();
                        actionItemAlertRepository.save(alert);
                    }
                }
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActionItemAlertResponse> getActionItemAlerts(Long actionItemId) {
        return actionItemAlertRepository.findByActionItemIdOrderByTriggeredAtDesc(actionItemId).stream()
                .map(this::toActionItemAlertResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void acknowledgeAlert(Long alertId, Long currentUserId) {
        ActionItemAlert alert = actionItemAlertRepository.findById(alertId)
                .orElseThrow(() -> new EntityNotFoundException("Alert not found: " + alertId));

        alert.setStatus(ActionItemAlert.AlertStatus.ACKNOWLEDGED);
        alert.setAcknowledgedAt(java.time.Instant.now());
        alert.setUpdatedBy(currentUserId);

        actionItemAlertRepository.save(alert);
    }

    @Override
    public void resolveAlert(Long alertId, String resolutionNotes, Long currentUserId) {
        ActionItemAlert alert = actionItemAlertRepository.findById(alertId)
                .orElseThrow(() -> new EntityNotFoundException("Alert not found: " + alertId));

        alert.setStatus(ActionItemAlert.AlertStatus.RESOLVED);
        alert.setResolvedAt(java.time.Instant.now());
        alert.setResolutionNotes(resolutionNotes);
        alert.setUpdatedBy(currentUserId);

        actionItemAlertRepository.save(alert);
    }

    private ActionItemAlertResponse toActionItemAlertResponse(ActionItemAlert alert) {
        return ActionItemAlertResponse.builder()
                .id(alert.getId())
                .actionItemId(alert.getActionItem() != null ? alert.getActionItem().getId() : null)
                .actionItemTitle(alert.getActionItem() != null ? alert.getActionItem().getTitle() : null)
                .alertType(alert.getAlertType())
                .message(alert.getMessage())
                .status(alert.getStatus())
                .recipientId(alert.getRecipient() != null ? alert.getRecipient().getId() : null)
                .recipientUsername(alert.getRecipient() != null ? alert.getRecipient().getUsername() : null)
                .triggeredAt(alert.getTriggeredAt())
                .acknowledgedAt(alert.getAcknowledgedAt())
                .resolvedAt(alert.getResolvedAt())
                .resolutionNotes(alert.getResolutionNotes())
                .createdAt(alert.getCreatedAt())
                .updatedAt(alert.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-U5: Report Template Customization
    // ----------------------------------------------------------------------

    @Override
    public AuditReportTemplateResponse createReportTemplate(AuditReportTemplateRequest request, Long currentUserId) {
        // If setting as default, unset other defaults for this report type
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            auditReportTemplateRepository.findByReportTypeAndIsDefaultTrueAndIsActiveTrue(request.getReportType())
                    .ifPresent(template -> {
                        template.setIsDefault(false);
                        auditReportTemplateRepository.save(template);
                    });
        }

        AuditReportTemplate template = AuditReportTemplate.builder()
                .name(request.getName())
                .description(request.getDescription())
                .reportType(request.getReportType())
                .isDefault(Boolean.TRUE.equals(request.getIsDefault()))
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .templateContent(request.getTemplateContent())
                .templateConfig(request.getTemplateConfig())
                .fileFormat(request.getFileFormat())
                .build();
        template.setCreatedBy(currentUserId);

        AuditReportTemplate saved = auditReportTemplateRepository.save(template);
        return toReportTemplateResponse(saved);
    }

    @Override
    public AuditReportTemplateResponse updateReportTemplate(Long templateId, AuditReportTemplateRequest request, Long currentUserId) {
        AuditReportTemplate template = auditReportTemplateRepository.findById(templateId)
                .orElseThrow(() -> new EntityNotFoundException("Template not found: " + templateId));

        // If setting as default, unset other defaults for this report type
        if (Boolean.TRUE.equals(request.getIsDefault()) && !template.getIsDefault()) {
            auditReportTemplateRepository.findByReportTypeAndIsDefaultTrueAndIsActiveTrue(template.getReportType())
                    .ifPresent(t -> {
                        t.setIsDefault(false);
                        auditReportTemplateRepository.save(t);
                    });
        }

        template.setName(request.getName());
        template.setDescription(request.getDescription());
        template.setReportType(request.getReportType());
        template.setIsDefault(Boolean.TRUE.equals(request.getIsDefault()));
        if (request.getIsActive() != null) {
            template.setIsActive(request.getIsActive());
        }
        template.setTemplateContent(request.getTemplateContent());
        template.setTemplateConfig(request.getTemplateConfig());
        template.setFileFormat(request.getFileFormat());
        template.setUpdatedBy(currentUserId);

        AuditReportTemplate saved = auditReportTemplateRepository.save(template);
        return toReportTemplateResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditReportTemplateResponse> getReportTemplates(ReportType reportType) {
        return auditReportTemplateRepository.findByReportTypeAndIsActiveTrue(reportType).stream()
                .map(this::toReportTemplateResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AuditReportTemplateResponse getDefaultTemplate(ReportType reportType) {
        AuditReportTemplate template = auditReportTemplateRepository
                .findByReportTypeAndIsDefaultTrueAndIsActiveTrue(reportType)
                .orElseThrow(() -> new EntityNotFoundException("Default template not found for report type: " + reportType));
        return toReportTemplateResponse(template);
    }

    private AuditReportTemplateResponse toReportTemplateResponse(AuditReportTemplate template) {
        return AuditReportTemplateResponse.builder()
                .id(template.getId())
                .name(template.getName())
                .description(template.getDescription())
                .reportType(template.getReportType())
                .isDefault(template.getIsDefault())
                .isActive(template.getIsActive())
                .templateContent(template.getTemplateContent())
                .templateConfig(template.getTemplateConfig())
                .fileFormat(template.getFileFormat())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }
}
