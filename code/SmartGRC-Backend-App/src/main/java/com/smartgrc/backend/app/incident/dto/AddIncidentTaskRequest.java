package com.smartgrc.backend.app.incident.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@NoArgsConstructor
public class AddIncidentTaskRequest {
    private String description;
    private String ownerUsername;
    private LocalDate dueDate;
}
