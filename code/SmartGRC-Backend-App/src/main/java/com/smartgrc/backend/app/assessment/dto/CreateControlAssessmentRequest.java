package com.smartgrc.backend.app.assessment.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateControlAssessmentRequest {

    private String name;
    private String description;

    private Long programId;   // optional
    private Long standardId;  // optional

    private LocalDate periodStart;
    private LocalDate periodEnd;

    // Controls to be included in this assessment
    private List<Long> controlIds;
}
