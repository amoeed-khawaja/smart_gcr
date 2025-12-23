package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.AssessmentStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AssessmentUpdateRequest {

    private String name;
    private String description;
    private AssessmentStatus status;
    private LocalDate dueDate;
}
