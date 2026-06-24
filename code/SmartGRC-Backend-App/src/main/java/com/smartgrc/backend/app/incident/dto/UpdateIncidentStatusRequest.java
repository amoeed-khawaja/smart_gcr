package com.smartgrc.backend.app.incident.dto;

import com.smartgrc.backend.app.incident.entity.IncidentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * UC-I2: Request DTO for updating incident status with validation.
 */
@Data
public class UpdateIncidentStatusRequest {
    @NotNull
    private IncidentStatus newStatus;
    
    private String comments; // Comments on the status change
    
    private String reason; // Reason for status change
}

