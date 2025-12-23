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
}
