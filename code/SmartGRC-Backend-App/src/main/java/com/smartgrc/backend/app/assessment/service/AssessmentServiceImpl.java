package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.*;
import com.smartgrc.backend.app.assessment.entity.*;
import com.smartgrc.backend.app.assessment.repository.AssessmentExceptionRepository;
import com.smartgrc.backend.app.assessment.repository.AssessmentItemRepository;
import com.smartgrc.backend.app.assessment.repository.AssessmentRepository;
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

@Service
@RequiredArgsConstructor
@Transactional
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentItemRepository assessmentItemRepository;
    private final AssessmentExceptionRepository assessmentExceptionRepository;

    private final ProgramRepository programRepository;
    private final StandardRepository standardRepository;
    private final UserRepository userRepository;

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

        // auto-create one item per requirement of the standard
        if (standard.getRequirements() != null) {
            for (StandardRequirement req : standard.getRequirements()) {
                AssessmentItem item = AssessmentItem.builder()
                        .assessment(saved)
                        .requirement(req)
                        .complianceLevel(ComplianceLevel.NOT_ASSESSED)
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

                if (dto.getComplianceLevel() != null) {
                    item.setComplianceLevel(dto.getComplianceLevel());
                }
                if (dto.getEvidence() != null) {
                    item.setEvidence(dto.getEvidence());
                }
                if (dto.getComments() != null) {
                    item.setComments(dto.getComments());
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
