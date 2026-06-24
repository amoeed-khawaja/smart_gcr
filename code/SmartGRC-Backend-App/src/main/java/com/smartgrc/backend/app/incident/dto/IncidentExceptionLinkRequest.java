package com.smartgrc.backend.app.incident.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * UC-I4: Request DTO for linking exceptions to incidents.
 */
@Data
public class IncidentExceptionLinkRequest {
    @NotNull
    private Long exceptionId;
    
    private String linkageReason; // Why this exception is linked to the incident
}

