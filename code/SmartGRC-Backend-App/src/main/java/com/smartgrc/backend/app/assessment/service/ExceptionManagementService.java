package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.ExceptionApprovalRequest;
import com.smartgrc.backend.app.assessment.dto.ExceptionExtendRequest;
import com.smartgrc.backend.app.assessment.dto.AssessmentExceptionResponse;

import java.util.List;

/**
 * UC-M4: Service for managing exceptions (extend, renew, revoke, approve).
 */
public interface ExceptionManagementService {
    AssessmentExceptionResponse extendException(Long exceptionId, ExceptionExtendRequest request, Long currentUserId);
    AssessmentExceptionResponse renewException(Long exceptionId, ExceptionExtendRequest request, Long currentUserId);
    AssessmentExceptionResponse revokeException(Long exceptionId, String reason, Long currentUserId);
    AssessmentExceptionResponse submitForApproval(Long exceptionId, Long approverId, Long currentUserId);
    AssessmentExceptionResponse approveException(Long exceptionId, ExceptionApprovalRequest request, Long currentUserId);
    List<AssessmentExceptionResponse> getExpiringExceptions(int daysThreshold);
    List<com.smartgrc.backend.app.assessment.dto.ExpiryAlertResponse> getExpiryAlerts(Long exceptionId);
    void acknowledgeAlert(Long alertId, Long currentUserId);
}

