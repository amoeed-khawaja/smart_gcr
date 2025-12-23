package com.smartgrc.backend.app.incident.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class IncidentTaskDto {

    private Long id;
    private Long incidentId;
    private String description;
    private String ownerUsername;
    private String status;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
