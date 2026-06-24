package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.TaskStatus;
import lombok.Data;

@Data
public class UpdateTaskStatusRequest {
    private TaskStatus newStatus;
    private String comments;
    private Integer progressPercentage;
}

