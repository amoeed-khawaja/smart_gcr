package com.smartgrc.backend.app.incident.dto;

import com.smartgrc.backend.app.incident.entity.IncidentSeverity;
import com.smartgrc.backend.app.incident.entity.IncidentType;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class CreateIncidentRequest {
    private String title;
    private String description;
    private IncidentType type;
    private String impact;
    private IncidentSeverity severity;
    private LocalDateTime occurrenceDateTime;
    private LocalDateTime discoveryDateTime;
}

