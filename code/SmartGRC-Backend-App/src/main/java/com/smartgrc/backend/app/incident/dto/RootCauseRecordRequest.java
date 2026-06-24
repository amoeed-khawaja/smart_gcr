package com.smartgrc.backend.app.incident.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UC-I3: Request DTO for root cause records.
 */
@Data
public class RootCauseRecordRequest {
    @NotBlank
    private String rootCauseAnalysis;
    
    private String status; // PENDING, COMPLETED, PENDING_VENDOR
    
    private String vendorNotes; // UC-I3: Notes if RCA pending external vendor
    
    private LocalDateTime followUpDate; // UC-I3: Follow-up date
}

