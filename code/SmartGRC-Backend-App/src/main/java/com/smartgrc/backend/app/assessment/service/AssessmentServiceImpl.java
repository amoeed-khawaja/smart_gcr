package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.*;
import com.smartgrc.backend.app.assessment.entity.*;
import com.smartgrc.backend.app.assessment.repository.AssessmentExceptionRepository;
import com.smartgrc.backend.app.assessment.repository.AssessmentItemRepository;
import com.smartgrc.backend.app.assessment.repository.AssessmentRepository;
import com.smartgrc.backend.app.assessment.repository.StatusHistoryRepository;
import com.smartgrc.backend.app.control.repository.ControlStandardMappingRepository;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentItemRepository assessmentItemRepository;
    private final AssessmentExceptionRepository assessmentExceptionRepository;
    private final StatusHistoryRepository statusHistoryRepository; // UC-M2: For status history

    private final ProgramRepository programRepository;
    private final StandardRepository standardRepository;
    private final UserRepository userRepository;
    private final ControlStandardMappingRepository controlMappingRepository; // UC-M1: For linking controls

    // ----------------------------------------------------------------------
    //  CREATE
    // ----------------------------------------------------------------------
    @Override
    public AssessmentResponse create(AssessmentCreateRequest request, Long currentUserId) {

        Program program = programRepository.findById(request.getProgramId())
                .orElseThrow(() -> new EntityNotFoundException("Program not found: " + request.getProgramId()));

        Standard standard = standardRepository.findById(request.getStandardId())
                .orElseThrow(() -> new EntityNotFoundException("Standard not found: " + request.getStandardId()));

        User owner = null;
        if (currentUserId != null) {
            owner = userRepository.findById(currentUserId).orElse(null);
        }

        String name = request.getName();
        if (name == null || name.isBlank()) {
            name = String.format("%s / %s assessment", program.getName(), standard.getName());
        }

        Assessment assessment = Assessment.builder()
                .name(name)
                .description(request.getDescription())
                .program(program)
                .standard(standard)
                .owner(owner)
                .status(AssessmentStatus.DRAFT)
                .dueDate(request.getDueDate())
                .build();

        Assessment saved = assessmentRepository.save(assessment);

        // UC-M1: Auto-create one item per requirement of the standard (or mapped control)
        // System creates assessment items per requirement (or mapped control)
        if (standard.getRequirements() != null) {
            for (StandardRequirement req : standard.getRequirements()) {
                // UC-M1: Try to find a mapped control for this requirement in the program
                com.smartgrc.backend.app.control.entity.Control mappedControl = null;
                if (program != null) {
                    List<com.smartgrc.backend.app.control.entity.ControlStandardMapping> mappings = 
                            controlMappingRepository.findByStandardRequirementIdAndProgramId(
                                    req.getId(), program.getId());
                    if (!mappings.isEmpty()) {
                        // Use the first mapped control (could be enhanced to support multiple)
                        mappedControl = mappings.get(0).getControl();
                    }
                }
                
                AssessmentItem item = AssessmentItem.builder()
                        .assessment(saved)
                        .requirement(req)
                        .control(mappedControl) // UC-M1: Link control if mapped
                        .complianceLevel(ComplianceLevel.NOT_ASSESSED)
                        .isMandatory(true) // UC-M1: Default to mandatory
                        .evidenceRequired(false) // UC-M1: Default to not required (can be configured)
                        .build();
                assessmentItemRepository.save(item);
            }
        }

        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    //  UPDATE
    // ----------------------------------------------------------------------
    @Override
    public AssessmentResponse update(Long id, AssessmentUpdateRequest request, Long currentUserId) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found: " + id));

        if (request.getName() != null) {
            assessment.setName(request.getName());
        }
        if (request.getDescription() != null) {
            assessment.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            assessment.setStatus(request.getStatus());
        }
        if (request.getDueDate() != null) {
            assessment.setDueDate(request.getDueDate());
        }

        Assessment saved = assessmentRepository.save(assessment);
        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    //  GET
    // ----------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public AssessmentResponse getById(Long id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found: " + id));
        return toResponse(assessment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponse> getByProgram(Long programId) {
        List<Assessment> list = assessmentRepository.findByProgramId(programId);
        List<AssessmentResponse> responses = new ArrayList<>();
        for (Assessment a : list) {
            responses.add(toResponse(a));
        }
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponse> getByProgramAndStandard(Long programId, Long standardId) {
        List<Assessment> list = assessmentRepository.findByProgramIdAndStandardId(programId, standardId);
        List<AssessmentResponse> responses = new ArrayList<>();
        for (Assessment a : list) {
            responses.add(toResponse(a));
        }
        return responses;
    }

    // ----------------------------------------------------------------------
    //  UPDATE ITEMS
    // ----------------------------------------------------------------------
    @Override
    public AssessmentResponse updateItems(Long assessmentId, List<AssessmentItemUpdateRequest> items) {

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found: " + assessmentId));

        if (items != null) {
            for (AssessmentItemUpdateRequest dto : items) {
                AssessmentItem item = assessmentItemRepository.findById(dto.getId())
                        .orElseThrow(() -> new EntityNotFoundException("Assessment item not found: " + dto.getId()));

                if (!item.getAssessment().getId().equals(assessmentId)) {
                    throw new IllegalArgumentException("Item " + dto.getId() + " does not belong to assessment " + assessmentId);
                }

                // UC-M2: Record status history when compliance level changes
                ComplianceLevel oldStatus = item.getComplianceLevel();
                if (dto.getComplianceLevel() != null && !dto.getComplianceLevel().equals(oldStatus)) {
                    // Record status change in history (currentUserId not available in this method)
                    StatusHistory history = StatusHistory.builder()
                            .assessmentItem(item)
                            .previousStatus(oldStatus)
                            .newStatus(dto.getComplianceLevel())
                            .rationale(dto.getJustification() != null ? dto.getJustification() : "Status updated")
                            .changedBy(null) // User info not available in this method
                            .changedAt(java.time.Instant.now())
                            .notes("Status changed via item update")
                            .build();
                    statusHistoryRepository.save(history);
                    
                    item.setComplianceLevel(dto.getComplianceLevel());
                }
                if (dto.getEvidence() != null) {
                    item.setEvidence(dto.getEvidence());
                }
                if (dto.getComments() != null) {
                    item.setComments(dto.getComments());
                }
                
                // UC-M1: Update remediation plan and justification
                if (dto.getRemediationPlan() != null) {
                    item.setRemediationPlan(dto.getRemediationPlan());
                }
                if (dto.getJustification() != null) {
                    item.setJustification(dto.getJustification());
                }

                assessmentItemRepository.save(item);
            }
        }

        // recompute overall score (simple average of numeric mapping)
        recalculateOverallScore(assessmentId);

        Assessment saved = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found after update: " + assessmentId));

        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    //  EXCEPTION
    // ----------------------------------------------------------------------
    @Override
    public AssessmentExceptionResponse createException(Long assessmentItemId,
                                                       AssessmentExceptionRequest request,
                                                       Long currentUserId) {

        AssessmentItem item = assessmentItemRepository.findById(assessmentItemId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment item not found: " + assessmentItemId));

        AssessmentException ex = AssessmentException.builder()
                .assessmentItem(item)
                .title(request.getTitle())
                .justification(request.getJustification())
                .mitigationPlan(request.getMitigationPlan())
                .targetDate(request.getTargetDate())
                .expiryDate(request.getExpiryDate()) // UC-M1: Expiry date
                .status(request.getStatus() != null ? request.getStatus() : ExceptionStatus.OPEN)
                .build();

        AssessmentException saved = assessmentExceptionRepository.save(ex);

        return AssessmentExceptionResponse.builder()
                .id(saved.getId())
                .assessmentItemId(item.getId())
                .title(saved.getTitle())
                .justification(saved.getJustification())
                .mitigationPlan(saved.getMitigationPlan())
                .targetDate(saved.getTargetDate())
                .expiryDate(saved.getExpiryDate()) // UC-M1
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .updatedAt(saved.getUpdatedAt())
                .build();
    }

    // ----------------------------------------------------------------------
    //  HELPERS
    // ----------------------------------------------------------------------
    private void recalculateOverallScore(Long assessmentId) {
        List<AssessmentItem> items = assessmentItemRepository.findByAssessmentId(assessmentId);
        if (items.isEmpty()) {
            return;
        }

        int total = 0;
        int count = 0;

        for (AssessmentItem item : items) {
            ComplianceLevel level = item.getComplianceLevel();
            if (level == null || level == ComplianceLevel.NOT_ASSESSED || level == ComplianceLevel.NOT_APPLICABLE) {
                continue;
            }
            int score;
            switch (level) {
                case NON_COMPLIANT -> score = 0;
                case PARTIALLY_COMPLIANT -> score = 50;
                case FULLY_COMPLIANT -> score = 100;
                default -> score = 0;
            }
            total += score;
            count++;
        }

        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found during scoring: " + assessmentId));

        if (count == 0) {
            assessment.setOverallScore(null);
        } else {
            assessment.setOverallScore(total / count);
        }

        assessmentRepository.save(assessment);
    }

    // ----------------------------------------------------------------------
    // UC-M1: Finalize Assessment
    // ----------------------------------------------------------------------
    @Override
    public AssessmentResponse finalizeAssessment(Long assessmentId, Long currentUserId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found: " + assessmentId));
        
        // UC-M1: Business Rule - Cannot complete if mandatory items unassessed
        List<AssessmentItem> items = assessmentItemRepository.findByAssessmentId(assessmentId);
        List<AssessmentItem> unassessedMandatory = items.stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsMandatory()) &&
                        (item.getComplianceLevel() == null || 
                         item.getComplianceLevel() == ComplianceLevel.NOT_ASSESSED))
                .toList();
        
        if (!unassessedMandatory.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot finalize assessment: " + unassessedMandatory.size() + 
                    " mandatory item(s) are not assessed. Please assess all mandatory items before finalizing.");
        }
        
        // UC-M1: Business Rule - For Non-Compliant, require Exception or Action Plan
        List<AssessmentItem> nonCompliantItems = items.stream()
                .filter(item -> item.getComplianceLevel() == ComplianceLevel.NON_COMPLIANT)
                .toList();
        
        for (AssessmentItem item : nonCompliantItems) {
            // Check if item has exception or remediation plan
            boolean hasException = assessmentExceptionRepository.findByAssessmentItemId(item.getId()).size() > 0;
            boolean hasRemediationPlan = item.getRemediationPlan() != null && !item.getRemediationPlan().isBlank();
            
            if (!hasException && !hasRemediationPlan) {
                throw new IllegalArgumentException(
                        "Cannot finalize assessment: Non-compliant item '" + 
                        (item.getRequirement() != null ? item.getRequirement().getCode() : "Item " + item.getId()) +
                        "' requires either an exception request or a remediation plan.");
            }
        }
        
        // UC-M1: Business Rule - For Partially Compliant, require remediation plan
        List<AssessmentItem> partiallyCompliantItems = items.stream()
                .filter(item -> item.getComplianceLevel() == ComplianceLevel.PARTIALLY_COMPLIANT)
                .toList();
        
        for (AssessmentItem item : partiallyCompliantItems) {
            if (item.getRemediationPlan() == null || item.getRemediationPlan().isBlank()) {
                throw new IllegalArgumentException(
                        "Cannot finalize assessment: Partially compliant item '" + 
                        (item.getRequirement() != null ? item.getRequirement().getCode() : "Item " + item.getId()) +
                        "' requires a remediation plan.");
            }
        }
        
        // UC-M1: Business Rule - For Not Applicable, require justification
        List<AssessmentItem> notApplicableItems = items.stream()
                .filter(item -> item.getComplianceLevel() == ComplianceLevel.NOT_APPLICABLE)
                .toList();
        
        for (AssessmentItem item : notApplicableItems) {
            if (item.getJustification() == null || item.getJustification().isBlank()) {
                throw new IllegalArgumentException(
                        "Cannot finalize assessment: Not Applicable item '" + 
                        (item.getRequirement() != null ? item.getRequirement().getCode() : "Item " + item.getId()) +
                        "' requires justification.");
            }
        }
        
        // UC-M1: Business Rule - Evidence may be mandatory by config
        for (AssessmentItem item : items) {
            if (Boolean.TRUE.equals(item.getEvidenceRequired()) && 
                (item.getEvidence() == null || item.getEvidence().isBlank())) {
                throw new IllegalArgumentException(
                        "Cannot finalize assessment: Item '" + 
                        (item.getRequirement() != null ? item.getRequirement().getCode() : "Item " + item.getId()) +
                        "' requires evidence but none is provided.");
            }
        }
        
        // Recalculate overall score
        recalculateOverallScore(assessmentId);
        
        // Set status to COMPLETED
        assessment.setStatus(AssessmentStatus.COMPLETED);
        Assessment saved = assessmentRepository.save(assessment);
        
        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    // UC-M1: Reopen Assessment
    // ----------------------------------------------------------------------
    @Override
    public AssessmentResponse reopenAssessment(Long assessmentId, Long currentUserId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found: " + assessmentId));
        
        // UC-M1: Business Rule - Only COMPLETED assessments can be reopened
        if (assessment.getStatus() != AssessmentStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Only completed assessments can be reopened. Current status: " + assessment.getStatus());
        }
        
        // Reopen to IN_PROGRESS
        assessment.setStatus(AssessmentStatus.IN_PROGRESS);
        Assessment saved = assessmentRepository.save(assessment);
        
        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    // UC-M1: Get Compliance Summary
    // ----------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public ComplianceSummaryResponse getComplianceSummary(Long assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found: " + assessmentId));
        
        List<AssessmentItem> items = assessmentItemRepository.findByAssessmentId(assessmentId);
        
        int totalItems = items.size();
        int assessedItems = (int) items.stream()
                .filter(item -> item.getComplianceLevel() != null && 
                        item.getComplianceLevel() != ComplianceLevel.NOT_ASSESSED)
                .count();
        int notAssessedItems = totalItems - assessedItems;
        int fullyCompliantItems = (int) items.stream()
                .filter(item -> item.getComplianceLevel() == ComplianceLevel.FULLY_COMPLIANT)
                .count();
        int partiallyCompliantItems = (int) items.stream()
                .filter(item -> item.getComplianceLevel() == ComplianceLevel.PARTIALLY_COMPLIANT)
                .count();
        int nonCompliantItems = (int) items.stream()
                .filter(item -> item.getComplianceLevel() == ComplianceLevel.NON_COMPLIANT)
                .count();
        int notApplicableItems = (int) items.stream()
                .filter(item -> item.getComplianceLevel() == ComplianceLevel.NOT_APPLICABLE)
                .count();
        
        // Calculate compliance percentage (excluding NOT_APPLICABLE and NOT_ASSESSED)
        int assessableItems = totalItems - notApplicableItems - notAssessedItems;
        int compliancePercentage = 0;
        if (assessableItems > 0) {
            int compliantScore = fullyCompliantItems * 100 + partiallyCompliantItems * 50;
            compliancePercentage = compliantScore / assessableItems;
        }
        
        // Status breakdown
        Map<String, Integer> statusBreakdown = new java.util.HashMap<>();
        statusBreakdown.put("FULLY_COMPLIANT", fullyCompliantItems);
        statusBreakdown.put("PARTIALLY_COMPLIANT", partiallyCompliantItems);
        statusBreakdown.put("NON_COMPLIANT", nonCompliantItems);
        statusBreakdown.put("NOT_APPLICABLE", notApplicableItems);
        statusBreakdown.put("NOT_ASSESSED", notAssessedItems);
        
        // Count items with exceptions
        int itemsWithExceptions = 0;
        int itemsWithRemediationPlans = 0;
        int itemsRequiringEvidence = 0;
        
        for (AssessmentItem item : items) {
            if (assessmentExceptionRepository.findByAssessmentItemId(item.getId()).size() > 0) {
                itemsWithExceptions++;
            }
            if (item.getRemediationPlan() != null && !item.getRemediationPlan().isBlank()) {
                itemsWithRemediationPlans++;
            }
            if (Boolean.TRUE.equals(item.getEvidenceRequired())) {
                itemsRequiringEvidence++;
            }
        }
        
        return ComplianceSummaryResponse.builder()
                .assessmentId(assessment.getId())
                .assessmentName(assessment.getName())
                .programName(assessment.getProgram() != null ? assessment.getProgram().getName() : null)
                .standardName(assessment.getStandard() != null ? assessment.getStandard().getName() : null)
                .totalItems(totalItems)
                .assessedItems(assessedItems)
                .notAssessedItems(notAssessedItems)
                .fullyCompliantItems(fullyCompliantItems)
                .partiallyCompliantItems(partiallyCompliantItems)
                .nonCompliantItems(nonCompliantItems)
                .notApplicableItems(notApplicableItems)
                .compliancePercentage(compliancePercentage)
                .statusBreakdown(statusBreakdown)
                .itemsWithExceptions(itemsWithExceptions)
                .itemsWithRemediationPlans(itemsWithRemediationPlans)
                .itemsRequiringEvidence(itemsRequiringEvidence)
                .build();
    }

    // ----------------------------------------------------------------------
    // UC-M2: Bulk Update Items
    // ----------------------------------------------------------------------
    @Override
    public AssessmentResponse bulkUpdateItems(Long assessmentId, 
                                               com.smartgrc.backend.app.assessment.dto.BulkUpdateRequest request, 
                                               Long currentUserId) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found: " + assessmentId));
        
        List<AssessmentItem> itemsToUpdate;
        
        if (request.getItemIds() != null && !request.getItemIds().isEmpty()) {
            // Update specific items
            itemsToUpdate = assessmentItemRepository.findAllById(request.getItemIds()).stream()
                    .filter(item -> item.getAssessment().getId().equals(assessmentId))
                    .toList();
        } else {
            // Update all items (optionally filtered by category/BU)
            itemsToUpdate = assessmentItemRepository.findByAssessmentId(assessmentId);
            // TODO: Add category/BU filtering if needed
        }
        
        User changedBy = currentUserId != null 
                ? userRepository.findById(currentUserId).orElse(null) 
                : null;
        
        // UC-M2: Business Rule - Non/Partial requires justification
        if (request.getComplianceLevel() == ComplianceLevel.NON_COMPLIANT || 
            request.getComplianceLevel() == ComplianceLevel.PARTIALLY_COMPLIANT) {
            if (request.getRationale() == null || request.getRationale().isBlank()) {
                throw new IllegalArgumentException(
                        "Rationale is required for " + request.getComplianceLevel() + " status");
            }
        }
        
        for (AssessmentItem item : itemsToUpdate) {
            ComplianceLevel oldStatus = item.getComplianceLevel();
            
            if (request.getComplianceLevel() != null && !request.getComplianceLevel().equals(oldStatus)) {
                // Record status change
                StatusHistory history = StatusHistory.builder()
                        .assessmentItem(item)
                        .previousStatus(oldStatus)
                        .newStatus(request.getComplianceLevel())
                        .rationale(request.getRationale())
                        .changedBy(changedBy)
                        .changedAt(java.time.Instant.now())
                        .notes("Bulk update")
                        .build();
                statusHistoryRepository.save(history);
                
                item.setComplianceLevel(request.getComplianceLevel());
                if (request.getRationale() != null) {
                    item.setJustification(request.getRationale());
                }
                assessmentItemRepository.save(item);
            }
        }
        
        recalculateOverallScore(assessmentId);
        Assessment saved = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment not found after bulk update: " + assessmentId));
        
        return toResponse(saved);
    }

    // ----------------------------------------------------------------------
    // UC-M2: Get Status History
    // ----------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<com.smartgrc.backend.app.assessment.dto.StatusHistoryResponse> getStatusHistory(Long itemId) {
        AssessmentItem item = assessmentItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment item not found: " + itemId));
        
        List<StatusHistory> history = statusHistoryRepository.findByAssessmentItemIdOrderByChangedAtDesc(itemId);
        
        return history.stream().map(h -> com.smartgrc.backend.app.assessment.dto.StatusHistoryResponse.builder()
                .id(h.getId())
                .assessmentItemId(itemId)
                .previousStatus(h.getPreviousStatus())
                .newStatus(h.getNewStatus())
                .rationale(h.getRationale())
                .changedById(h.getChangedBy() != null ? h.getChangedBy().getId() : null)
                .changedByName(h.getChangedBy() != null ? h.getChangedBy().getUsername() : null)
                .changedAt(h.getChangedAt())
                .notes(h.getNotes())
                .build())
                .toList();
    }

    private AssessmentResponse toResponse(Assessment assessment) {
        List<AssessmentItem> items = assessmentItemRepository.findByAssessmentId(assessment.getId());

        List<AssessmentResponse.ItemSummary> itemSummaries = new ArrayList<>();
        for (AssessmentItem item : items) {
            StandardRequirement req = item.getRequirement();
            com.smartgrc.backend.app.control.entity.Control ctrl = item.getControl();

            AssessmentResponse.ItemSummary summary = AssessmentResponse.ItemSummary.builder()
                    .id(item.getId())
                    .requirementId(req != null ? req.getId() : null)
                    .requirementCode(req != null ? req.getCode() : null)
                    .requirementTitle(req != null ? req.getTitle() : null)
                    .controlId(ctrl != null ? ctrl.getId() : null)
                    .controlCode(ctrl != null ? ctrl.getCode() : null)
                    .controlName(ctrl != null ? ctrl.getName() : null)
                    .complianceLevel(item.getComplianceLevel())
                    .evidence(item.getEvidence())
                    .comments(item.getComments())
                    .remediationPlan(item.getRemediationPlan()) // UC-M1
                    .justification(item.getJustification()) // UC-M1
                    .isMandatory(item.getIsMandatory()) // UC-M1
                    .evidenceRequired(item.getEvidenceRequired()) // UC-M1
                    .build();

            itemSummaries.add(summary);
        }

        Program program = assessment.getProgram();
        Standard standard = assessment.getStandard();
        User owner = assessment.getOwner();

        return AssessmentResponse.builder()
                .id(assessment.getId())
                .name(assessment.getName())
                .description(assessment.getDescription())
                .programId(program != null ? program.getId() : null)
                .programName(program != null ? program.getName() : null)
                .standardId(standard != null ? standard.getId() : null)
                .standardName(standard != null ? standard.getName() : null)
                .ownerId(owner != null ? owner.getId() : null)
                .ownerUsername(owner != null ? owner.getUsername() : null)
                .status(assessment.getStatus())
                .dueDate(assessment.getDueDate())
                .overallScore(assessment.getOverallScore())
                .createdAt(assessment.getCreatedAt())
                .updatedAt(assessment.getUpdatedAt())
                .items(itemSummaries)
                .build();
    }
}
