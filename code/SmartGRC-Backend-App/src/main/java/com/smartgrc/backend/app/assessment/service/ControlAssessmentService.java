package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.ControlAssessmentDetailResponse;
import com.smartgrc.backend.app.assessment.dto.ControlAssessmentSummaryResponse;
import com.smartgrc.backend.app.assessment.dto.CreateControlAssessmentRequest;
import com.smartgrc.backend.app.assessment.dto.UpdateControlAssessmentItemRequest;
import com.smartgrc.backend.app.assessment.entity.ControlAssessmentStatus;

import java.util.List;

public interface ControlAssessmentService {

    ControlAssessmentDetailResponse create(CreateControlAssessmentRequest request, Long currentUserId);

    ControlAssessmentDetailResponse get(Long id);

    List<ControlAssessmentSummaryResponse> list(Long programId, Long standardId, ControlAssessmentStatus status);

    ControlAssessmentDetailResponse updateItem(Long assessmentId, Long itemId,
                                               UpdateControlAssessmentItemRequest request,
                                               Long currentUserId);
}
