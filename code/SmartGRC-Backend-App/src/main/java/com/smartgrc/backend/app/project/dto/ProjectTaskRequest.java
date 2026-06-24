package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.TaskStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ProjectTaskRequest {
    private String title;
    private String description;
    private TaskStatus status;
    private Long assigneeId;
    private LocalDate dueDate;
    private Double estimatedHours;
    private String priority;
    private Boolean isBlocked;
    private String blockedReason;
    private String dependencies;
    private Long milestoneId;
    private Integer progressPercentage;
}

