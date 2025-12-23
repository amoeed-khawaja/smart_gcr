package com.smartgrc.backend.app.incident.dto;

import com.smartgrc.backend.app.incident.entity.IncidentSeverity;
import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateIncidentRequest {
    private IncidentSeverity severity;
    private IncidentStatus status;
    private String category; // optional future use
    private String incidentManagerUsername;
    private String resolutionSummary;
    private String rootCause;
    private String postMortemSummary;
}
