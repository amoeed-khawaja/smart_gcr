package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ControlAssessmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
public class ControlAssessmentSummaryResponse {

    private Long id;
    private String name;
    private String description;

    private Long programId;
    private String programName;

    private Long standardId;
    private String standardCode;
    private String standardName;

    private LocalDate periodStart;
    private LocalDate periodEnd;

    private ControlAssessmentStatus status;

    private int totalControls;
    private int passedCount;
    private int failedCount;
    private int exceptionCount;
    private int notAssessedCount;

    private Instant createdAt;
    private Instant updatedAt;
}
