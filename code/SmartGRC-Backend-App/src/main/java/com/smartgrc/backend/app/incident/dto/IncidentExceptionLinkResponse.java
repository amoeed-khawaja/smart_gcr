package com.smartgrc.backend.app.incident.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UC-I4: Response DTO for incident-exception links.
 */
@Data
@Builder
public class IncidentExceptionLinkResponse {
    private Long id;
    private Long incidentId;
    private String incidentTitle;
    private Long exceptionId;
    private String exceptionDescription;
    private String linkageReason;
    private Boolean autoReviewTriggered;
    private LocalDateTime autoReviewDate;
    private LocalDateTime createdAt;
}

