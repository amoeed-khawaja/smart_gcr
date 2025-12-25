package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ExceptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentExceptionResponse {

    private Long id;
    private Long assessmentItemId;

    private String title;
    private String justification;
    private String mitigationPlan;

    private LocalDate targetDate;
    private LocalDate expiryDate; // UC-M1: Expiry date for exception
    private ExceptionStatus status;

    private Instant createdAt;
    private Instant updatedAt;
}
