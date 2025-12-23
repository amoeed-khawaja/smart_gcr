package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ControlAssessmentItemStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateControlAssessmentItemRequest {

    private ControlAssessmentItemStatus status;  // PASSED / FAILED / EXCEPTION / NOT_ASSESSED
    private Integer score;                       // 0–100
    private String comments;
    private String evidenceLinks;

    private LocalDate lastReviewedDate;
    private LocalDate nextReviewDate;

    private Boolean exceptionApproved;
    private String exceptionReason;
    private LocalDate exceptionUntil;
}
