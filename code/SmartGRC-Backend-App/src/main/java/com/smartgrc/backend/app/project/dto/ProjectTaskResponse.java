package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectTaskResponse {
    private Long id;
    private Long projectId;
    private String title;
    private String description;
    private TaskStatus status;
    private Long assigneeId;
    private String assigneeUsername;
    private LocalDate dueDate;
    private LocalDate completedDate;
    private Integer progressPercentage;
    private Double estimatedHours;
    private Double actualHours;
    private String priority;
    private Boolean isBlocked;
    private String blockedReason;
    private String dependencies;
    private Long milestoneId;
    private String milestoneName;
    private List<TaskStatusHistoryResponse> statusHistory;
    private Instant createdAt;
    private Instant updatedAt;
}

