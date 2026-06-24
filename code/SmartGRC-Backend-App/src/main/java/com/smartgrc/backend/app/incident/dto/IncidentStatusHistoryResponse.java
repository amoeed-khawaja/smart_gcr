package com.smartgrc.backend.app.incident.dto;

import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UC-I2: Response DTO for incident status history.
 */
@Data
@Builder
public class IncidentStatusHistoryResponse {
    private Long id;
    private Long incidentId;
    private IncidentStatus previousStatus;
    private IncidentStatus newStatus;
    private String comments;
    private String reason;
    private Long changedById;
    private String changedByUsername;
    private LocalDateTime changedAt;
}

