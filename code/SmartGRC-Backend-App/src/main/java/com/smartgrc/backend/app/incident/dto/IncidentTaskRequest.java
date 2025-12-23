package com.smartgrc.backend.app.incident.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class IncidentTaskRequest {

    @NotBlank(message = "Task title is required")
    private String title;

    private String description;

    private String status;      // "OPEN", "IN_PROGRESS", "DONE", etc.

    private LocalDate dueDate;

    private Long assigneeId;    // User.id
}
