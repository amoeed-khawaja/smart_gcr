package com.smartgrc.backend.app.incident.dto;

import com.smartgrc.backend.app.incident.entity.IncidentSeverity;
import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import com.smartgrc.backend.app.incident.entity.IncidentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class IncidentRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Incident type is required")
    private IncidentType type;

    /**
     * e.g. "Confidentiality", "Integrity", "Availability"
     */
    private String impact;

    @NotNull(message = "Severity is required")
    private IncidentSeverity severity;

    /**
     * Optional; if null, default will be IncidentStatus.OPEN
     */
    private IncidentStatus status;

    private LocalDateTime discoveredAt;
    private LocalDateTime resolvedAt;

    private Long incidentManagerId; // User.id
    private Long assigneeId;        // User.id
    private Long reporterId;        // User.id
}
