package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC-R1: Response for risk mitigation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskMitigationResponse {
    private Long id;
    private Long riskId;
    private Long controlId;
    private String controlCode;
    private String controlName;
    private Long implementationId;
    private String implementationName;
    private String description;
    private String mitigationType; // "CONTROL" or "IMPLEMENTATION"
    private Integer effectiveness;
    
    // UC-R4: Enhanced fields for implementation status tracking
    private String implementationStatus; // PLANNED, IN_PROGRESS, IN_PLACE, RETIRED
    private Boolean isRetired; // True if implementation is retired
    private String warning; // Warning message if implementation is retired or planned
    private Long controlIdForImplementation; // Control ID if mitigation is an implementation
}

