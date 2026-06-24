package com.smartgrc.backend.app.incident.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UC-I3: Response DTO for lessons learned.
 */
@Data
@Builder
public class LessonLearnedResponse {
    private Long id;
    private Long incidentId;
    private String lesson;
    private String improvementAction;
    private Long actionOwnerId;
    private String actionOwnerUsername;
    private LocalDateTime actionDueDate;
    private String actionStatus;
    private Long createdById;
    private String createdByUsername;
    private LocalDateTime createdAt;
}

