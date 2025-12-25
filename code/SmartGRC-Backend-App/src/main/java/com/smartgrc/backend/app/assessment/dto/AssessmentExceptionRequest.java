package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ExceptionStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AssessmentExceptionRequest {

    private String title;
    private String justification;
    private String mitigationPlan;
    private LocalDate targetDate;
    private LocalDate expiryDate; // UC-M1: Expiry date for exception
    private ExceptionStatus status;
}
