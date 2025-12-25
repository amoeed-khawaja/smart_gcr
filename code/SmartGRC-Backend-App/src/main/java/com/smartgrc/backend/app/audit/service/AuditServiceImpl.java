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

        AuditFinding finding = new AuditFinding();
        finding.setAudit(audit);
        mapFindingToEntity(request, finding);
        finding.setCreatedBy(currentUserId);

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

        mapFindingToEntity(request, finding);
        finding.setUpdatedBy(currentUserId);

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
                .status(f.getStatus())
                .statement(f.getStatement())
                .rootCause(f.getRootCause())
                .correctiveAction(f.getCorrectiveAction())
                .correctiveActionPlan(f.getCorrectiveActionPlan())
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
}
