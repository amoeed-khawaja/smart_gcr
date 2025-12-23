package com.smartgrc.backend.app.assessment.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AssessmentCreateRequest {

    private Long programId;
    private Long standardId;

    private String name;
    private String description;

    private LocalDate dueDate;
}
