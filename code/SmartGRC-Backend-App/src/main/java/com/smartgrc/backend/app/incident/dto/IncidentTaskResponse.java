package com.smartgrc.backend.app.incident.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentTaskResponse {

    private Long id;

    private Long incidentId;

    private String title;
    private String description;
    private String status;
    private LocalDate dueDate;

    private Long assigneeId;
    private String assigneeUsername;
}
