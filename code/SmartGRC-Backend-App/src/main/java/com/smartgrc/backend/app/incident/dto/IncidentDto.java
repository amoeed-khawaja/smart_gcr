package com.smartgrc.backend.app.incident.dto;

import com.smartgrc.backend.app.incident.entity.IncidentSeverity;
import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import com.smartgrc.backend.app.incident.entity.IncidentType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
public class IncidentDto {

    private Long id;
    private String title;
    private String description;
    private IncidentType type;
    private String impact;
    private IncidentSeverity severity;
    private IncidentStatus status;

    private LocalDateTime occurrenceDateTime;
    private LocalDateTime discoveryDateTime;
    private LocalDateTime resolutionDateTime;

    private String createdByUsername;
    private String incidentManagerUsername;

    private String resolutionSummary;
    private String rootCause;
    private String postMortemSummary;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
