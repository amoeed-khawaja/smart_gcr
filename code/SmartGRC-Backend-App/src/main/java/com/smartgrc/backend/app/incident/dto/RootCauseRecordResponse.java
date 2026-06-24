package com.smartgrc.backend.app.incident.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UC-I3: Response DTO for root cause records.
 */
@Data
@Builder
public class RootCauseRecordResponse {
    private Long id;
    private Long incidentId;
    private String rootCauseAnalysis;
    private String status;
    private String vendorNotes;
    private LocalDateTime followUpDate;
    private Long createdById;
    private String createdByUsername;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}

