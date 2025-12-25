package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.*;

import java.util.List;

public interface AssessmentService {

    AssessmentResponse create(AssessmentCreateRequest request, Long currentUserId);

    AssessmentResponse update(Long id, AssessmentUpdateRequest request, Long currentUserId);

    AssessmentResponse getById(Long id);

    List<AssessmentResponse> getByProgram(Long programId);

    List<AssessmentResponse> getByProgramAndStandard(Long programId, Long standardId);

    AssessmentResponse updateItems(Long assessmentId, List<AssessmentItemUpdateRequest> items);

    AssessmentExceptionResponse createException(Long assessmentItemId,
                                                AssessmentExceptionRequest request,
                                                Long currentUserId);
    
    // UC-M1: Finalize assessment with validation
    AssessmentResponse finalizeAssessment(Long assessmentId, Long currentUserId);
    
    // UC-M1: Reopen assessment (authorized roles)
    AssessmentResponse reopenAssessment(Long assessmentId, Long currentUserId);
    
    // UC-M1: Get compliance summary report
    ComplianceSummaryResponse getComplianceSummary(Long assessmentId);
    
    // UC-M2: Bulk update assessment items
    AssessmentResponse bulkUpdateItems(Long assessmentId, com.smartgrc.backend.app.assessment.dto.BulkUpdateRequest request, Long currentUserId);
    
    // UC-M2: Get status history for an item
    List<com.smartgrc.backend.app.assessment.dto.StatusHistoryResponse> getStatusHistory(Long itemId);
}
