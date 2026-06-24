package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.*;
import com.smartgrc.backend.app.assessment.entity.*;
import com.smartgrc.backend.app.assessment.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-M4: Implementation for exception management.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ExceptionManagementServiceImpl implements ExceptionManagementService {

    private final AssessmentExceptionRepository exceptionRepository;
    private final ExceptionApprovalRepository approvalRepository;
    private final ExpiryAlertRepository alertRepository;
    private final UserRepository userRepository;

    @Override
    public AssessmentExceptionResponse extendException(Long exceptionId, ExceptionExtendRequest request, Long currentUserId) {
        AssessmentException exception = exceptionRepository.findById(exceptionId)
                .orElseThrow(() -> new EntityNotFoundException("Exception not found: " + exceptionId));

        if (exception.getStatus() == ExceptionStatus.CLOSED) {
            throw new IllegalArgumentException("Cannot extend a closed exception");
        }

        exception.setExpiryDate(request.getNewExpiryDate());
        if (request.getJustification() != null) {
            exception.setJustification(exception.getJustification() + "\n\nExtended: " + request.getJustification());
        }

        AssessmentException saved = exceptionRepository.save(exception);
        return toResponse(saved);
    }

    @Override
    public AssessmentExceptionResponse renewException(Long exceptionId, ExceptionExtendRequest request, Long currentUserId) {
        AssessmentException exception = exceptionRepository.findById(exceptionId)
                .orElseThrow(() -> new EntityNotFoundException("Exception not found: " + exceptionId));

        // Renew: close old exception, create new one
        exception.setStatus(ExceptionStatus.CLOSED);

        AssessmentException newException = AssessmentException.builder()
                .assessmentItem(exception.getAssessmentItem())
                .title(exception.getTitle() + " (Renewed)")
                .justification(request.getJustification() != null ? request.getJustification() : exception.getJustification())
                .mitigationPlan(exception.getMitigationPlan())
                .targetDate(exception.getTargetDate())
                .expiryDate(request.getNewExpiryDate())
                .status(ExceptionStatus.OPEN)
                .build();

        AssessmentException saved = exceptionRepository.save(newException);
        return toResponse(saved);
    }

    @Override
    public AssessmentExceptionResponse revokeException(Long exceptionId, String reason, Long currentUserId) {
        AssessmentException exception = exceptionRepository.findById(exceptionId)
                .orElseThrow(() -> new EntityNotFoundException("Exception not found: " + exceptionId));

        exception.setStatus(ExceptionStatus.CLOSED);
        if (reason != null) {
            exception.setJustification(exception.getJustification() + "\n\nRevoked: " + reason);
        }

        AssessmentException saved = exceptionRepository.save(exception);
        return toResponse(saved);
    }

    @Override
    public AssessmentExceptionResponse submitForApproval(Long exceptionId, Long approverId, Long currentUserId) {
        AssessmentException exception = exceptionRepository.findById(exceptionId)
                .orElseThrow(() -> new EntityNotFoundException("Exception not found: " + exceptionId));

        User approver = approverId != null
                ? userRepository.findById(approverId).orElseThrow(() -> new EntityNotFoundException("Approver not found"))
                : null;

        ExceptionApproval approval = ExceptionApproval.builder()
                .exception(exception)
                .approvalStatus(ApprovalStatus.PENDING)
                .approver(approver)
                .build();

        approvalRepository.save(approval);
        return toResponse(exception);
    }

    @Override
    public AssessmentExceptionResponse approveException(Long exceptionId, ExceptionApprovalRequest request, Long currentUserId) {
        AssessmentException exception = exceptionRepository.findById(exceptionId)
                .orElseThrow(() -> new EntityNotFoundException("Exception not found: " + exceptionId));

        User approver = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("Approver not found"));

        ExceptionApproval approval = approvalRepository.findByExceptionIdAndApprovalStatus(exceptionId, ApprovalStatus.PENDING)
                .orElseThrow(() -> new EntityNotFoundException("No pending approval found for exception"));

        approval.setApprovalStatus(request.getDecision());
        approval.setApprover(approver);
        approval.setApprovedAt(Instant.now());
        approval.setComments(request.getComments());

        if (request.getDecision() == ApprovalStatus.REJECTED) {
            if (request.getRejectionReason() == null || request.getRejectionReason().isBlank()) {
                throw new IllegalArgumentException("Rejection reason is required");
            }
            approval.setRejectionReason(request.getRejectionReason());
            exception.setStatus(ExceptionStatus.CLOSED);
        } else if (request.getDecision() == ApprovalStatus.APPROVED) {
            exception.setApprovedBy(approver);
            exception.setApprovedAt(Instant.now());
        }

        approvalRepository.save(approval);
        AssessmentException saved = exceptionRepository.save(exception);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentExceptionResponse> getExpiringExceptions(int daysThreshold) {
        LocalDate thresholdDate = LocalDate.now().plusDays(daysThreshold);
        List<AssessmentException> exceptions = exceptionRepository.findAll().stream()
                .filter(ex -> ex.getExpiryDate() != null
                        && ex.getExpiryDate().isBefore(thresholdDate)
                        && ex.getStatus() == ExceptionStatus.OPEN)
                .collect(Collectors.toList());
        return exceptions.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpiryAlertResponse> getExpiryAlerts(Long exceptionId) {
        List<ExpiryAlert> alerts = alertRepository.findByExceptionIdOrderByAlertDateDesc(exceptionId);
        return alerts.stream().map(this::toAlertResponse).collect(Collectors.toList());
    }

    @Override
    public void acknowledgeAlert(Long alertId, Long currentUserId) {
        ExpiryAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new EntityNotFoundException("Alert not found: " + alertId));

        alert.setIsAcknowledged(true);
        alert.setAcknowledgedAt(Instant.now());
        alert.setAcknowledgedById(currentUserId);
        alertRepository.save(alert);
    }

    private AssessmentExceptionResponse toResponse(AssessmentException exception) {
        return AssessmentExceptionResponse.builder()
                .id(exception.getId())
                .assessmentItemId(exception.getAssessmentItem().getId())
                .title(exception.getTitle())
                .justification(exception.getJustification())
                .mitigationPlan(exception.getMitigationPlan())
                .targetDate(exception.getTargetDate())
                .expiryDate(exception.getExpiryDate())
                .status(exception.getStatus())
                .createdAt(exception.getCreatedAt())
                .updatedAt(exception.getUpdatedAt())
                .build();
    }

    private ExpiryAlertResponse toAlertResponse(ExpiryAlert alert) {
        return ExpiryAlertResponse.builder()
                .id(alert.getId())
                .exceptionId(alert.getException().getId())
                .alertType(alert.getAlertType())
                .alertDate(alert.getAlertDate())
                .expiryDate(alert.getExpiryDate())
                .isAcknowledged(alert.getIsAcknowledged())
                .acknowledgedAt(alert.getAcknowledgedAt())
                .acknowledgedById(alert.getAcknowledgedById())
                .message(alert.getMessage())
                .build();
    }
}

