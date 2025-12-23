package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.ControlAssessmentDetailResponse;
import com.smartgrc.backend.app.assessment.dto.ControlAssessmentSummaryResponse;
import com.smartgrc.backend.app.assessment.dto.CreateControlAssessmentRequest;
import com.smartgrc.backend.app.assessment.dto.UpdateControlAssessmentItemRequest;
import com.smartgrc.backend.app.assessment.entity.*;
import com.smartgrc.backend.app.assessment.repository.ControlAssessmentItemRepository;
import com.smartgrc.backend.app.assessment.repository.ControlAssessmentRepository;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ControlAssessmentServiceImpl implements ControlAssessmentService {

    private final ControlAssessmentRepository assessmentRepository;
    private final ControlAssessmentItemRepository itemRepository;
    private final ControlRepository controlRepository;
    private final ProgramRepository programRepository;
    private final StandardRepository standardRepository;

    // -------------------------------------------------------------------------
    // CREATE
    // -------------------------------------------------------------------------
    @Override
    public ControlAssessmentDetailResponse create(CreateControlAssessmentRequest request, Long currentUserId) {

        ControlAssessment assessment = new ControlAssessment();
        assessment.setName(request.getName());
        assessment.setDescription(request.getDescription());
        assessment.setPeriodStart(request.getPeriodStart());
        assessment.setPeriodEnd(request.getPeriodEnd());
        assessment.setStatus(ControlAssessmentStatus.PLANNED);

        if (request.getProgramId() != null) {
            Program program = programRepository.findById(request.getProgramId())
                    .orElseThrow(() -> new EntityNotFoundException("Program not found: " + request.getProgramId()));
            assessment.setProgram(program);
        }

        if (request.getStandardId() != null) {
            Standard standard = standardRepository.findById(request.getStandardId())
                    .orElseThrow(() -> new EntityNotFoundException("Standard not found: " + request.getStandardId()));
            assessment.setStandard(standard);
        }

        // Initial timestamps via BaseAuditEntity if you are setting them in listeners
        // or you can explicitly set createdBy/updatedBy if needed.

        // Persist assessment first
        assessment = assessmentRepository.save(assessment);

        // Create items for each control
        if (request.getControlIds() != null) {
            for (Long controlId : request.getControlIds()) {
                Control control = controlRepository.findById(controlId)
                        .orElseThrow(() -> new EntityNotFoundException("Control not found: " + controlId));

                ControlAssessmentItem item = ControlAssessmentItem.builder()
                        .assessment(assessment)
                        .control(control)
                        .status(ControlAssessmentItemStatus.NOT_ASSESSED)
                        .build();

                assessment.getItems().add(item);
            }
        }

        assessment = assessmentRepository.save(assessment);

        return toDetailResponse(assessment);
    }

    // -------------------------------------------------------------------------
    // GET
    // -------------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public ControlAssessmentDetailResponse get(Long id) {
        ControlAssessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ControlAssessment not found: " + id));
        return toDetailResponse(assessment);
    }

    // -------------------------------------------------------------------------
    // LIST
    // -------------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ControlAssessmentSummaryResponse> list(Long programId, Long standardId, ControlAssessmentStatus status) {

        List<ControlAssessment> list;

        if (programId != null && standardId != null && status != null) {
            list = assessmentRepository.findByProgramIdAndStandardIdAndStatus(programId, standardId, status);
        } else if (programId != null) {
            list = assessmentRepository.findByProgramId(programId);
        } else if (standardId != null) {
            list = assessmentRepository.findByStandardId(standardId);
        } else if (status != null) {
            list = assessmentRepository.findByStatus(status);
        } else {
            list = assessmentRepository.findAll();
        }

        return list.stream()
                .map(this::toSummaryResponse)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // UPDATE ITEM
    // -------------------------------------------------------------------------
    @Override
    public ControlAssessmentDetailResponse updateItem(Long assessmentId, Long itemId,
                                                      UpdateControlAssessmentItemRequest request,
                                                      Long currentUserId) {

        ControlAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new EntityNotFoundException("ControlAssessment not found: " + assessmentId));

        ControlAssessmentItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("ControlAssessmentItem not found: " + itemId));

        if (!item.getAssessment().getId().equals(assessment.getId())) {
            throw new IllegalArgumentException("Item does not belong to given assessment");
        }

        if (request.getStatus() != null) {
            item.setStatus(request.getStatus());
        }
        if (request.getScore() != null) {
            item.setScore(request.getScore());
        }
        if (request.getComments() != null) {
            item.setComments(request.getComments());
        }
        if (request.getEvidenceLinks() != null) {
            item.setEvidenceLinks(request.getEvidenceLinks());
        }
        if (request.getLastReviewedDate() != null) {
            item.setLastReviewedDate(request.getLastReviewedDate());
        }
        if (request.getNextReviewDate() != null) {
            item.setNextReviewDate(request.getNextReviewDate());
        }
        if (request.getExceptionApproved() != null) {
            item.setExceptionApproved(request.getExceptionApproved());
        }
        if (request.getExceptionReason() != null) {
            item.setExceptionReason(request.getExceptionReason());
        }
        if (request.getExceptionUntil() != null) {
            item.setExceptionUntil(request.getExceptionUntil());
        }

        // Update item & parent
        itemRepository.save(item);

        // Optionally adjust assessment status if items are being worked on
        if (assessment.getStatus() == ControlAssessmentStatus.PLANNED) {
            assessment.setStatus(ControlAssessmentStatus.IN_PROGRESS);
        }
        assessmentRepository.save(assessment);

        return toDetailResponse(assessment);
    }

    // -------------------------------------------------------------------------
    // MAPPERS
    // -------------------------------------------------------------------------
    private ControlAssessmentSummaryResponse toSummaryResponse(ControlAssessment a) {

        var counts = countItems(a);

        return ControlAssessmentSummaryResponse.builder()
                .id(a.getId())
                .name(a.getName())
                .description(a.getDescription())
                .programId(a.getProgram() != null ? a.getProgram().getId() : null)
                .programName(a.getProgram() != null ? a.getProgram().getName() : null)
                .standardId(a.getStandard() != null ? a.getStandard().getId() : null)
                .standardCode(a.getStandard() != null ? a.getStandard().getCode() : null)
                .standardName(a.getStandard() != null ? a.getStandard().getName() : null)
                .periodStart(a.getPeriodStart())
                .periodEnd(a.getPeriodEnd())
                .status(a.getStatus())
                .totalControls(counts.total)
                .passedCount(counts.passed)
                .failedCount(counts.failed)
                .exceptionCount(counts.exception)
                .notAssessedCount(counts.notAssessed)
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }

    private ControlAssessmentDetailResponse toDetailResponse(ControlAssessment a) {

        var counts = countItems(a);

        List<ControlAssessmentDetailResponse.Item> items = a.getItems().stream()
                .map(i -> ControlAssessmentDetailResponse.Item.builder()
                        .id(i.getId())
                        .controlId(i.getControl().getId())
                        .controlCode(i.getControl().getCode())
                        .controlName(i.getControl().getName())
                        .status(i.getStatus())
                        .score(i.getScore())
                        .comments(i.getComments())
                        .evidenceLinks(i.getEvidenceLinks())
                        .lastReviewedDate(i.getLastReviewedDate())
                        .nextReviewDate(i.getNextReviewDate())
                        .exceptionApproved(i.getExceptionApproved())
                        .exceptionReason(i.getExceptionReason())
                        .exceptionUntil(i.getExceptionUntil())
                        .build()
                )
                .collect(Collectors.toList());

        return ControlAssessmentDetailResponse.builder()
                .id(a.getId())
                .name(a.getName())
                .description(a.getDescription())
                .programId(a.getProgram() != null ? a.getProgram().getId() : null)
                .programName(a.getProgram() != null ? a.getProgram().getName() : null)
                .standardId(a.getStandard() != null ? a.getStandard().getId() : null)
                .standardCode(a.getStandard() != null ? a.getStandard().getCode() : null)
                .standardName(a.getStandard() != null ? a.getStandard().getName() : null)
                .periodStart(a.getPeriodStart())
                .periodEnd(a.getPeriodEnd())
                .status(a.getStatus())
                .totalControls(counts.total)
                .passedCount(counts.passed)
                .failedCount(counts.failed)
                .exceptionCount(counts.exception)
                .notAssessedCount(counts.notAssessed)
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .items(items)
                .build();
    }

    private static class ItemCounts {
        int total;
        int passed;
        int failed;
        int exception;
        int notAssessed;
    }

    private ItemCounts countItems(ControlAssessment a) {
        ItemCounts c = new ItemCounts();
        c.total = a.getItems().size();

        for (ControlAssessmentItem item : a.getItems()) {
            if (item.getStatus() == null) {
                c.notAssessed++;
                continue;
            }
            switch (item.getStatus()) {
                case PASSED -> c.passed++;
                case FAILED -> c.failed++;
                case EXCEPTION -> c.exception++;
                case NOT_ASSESSED -> c.notAssessed++;
            }
        }
        return c;
    }
}
