package com.smartgrc.backend.app.incident.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UC-I3: Request DTO for lessons learned.
 */
@Data
public class LessonLearnedRequest {
    @NotBlank
    private String lesson;
    
    private String improvementAction;
    
    private Long actionOwnerId; // Owner of the improvement action
    
    private LocalDateTime actionDueDate; // Due date for improvement action
    
    private String actionStatus; // PENDING, IN_PROGRESS, COMPLETED
}

