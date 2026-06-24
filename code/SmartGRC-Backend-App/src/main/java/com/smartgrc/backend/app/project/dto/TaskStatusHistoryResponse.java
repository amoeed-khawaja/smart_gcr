package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskStatusHistoryResponse {
    private Long id;
    private Long taskId;
    private TaskStatus oldStatus;
    private TaskStatus newStatus;
    private Instant changedAt;
    private Long changedById;
    private String changedByUsername;
    private String comments;
    private Integer progressPercentage;
}

