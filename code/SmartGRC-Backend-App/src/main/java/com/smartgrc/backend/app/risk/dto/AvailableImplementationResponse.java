package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC-R4: Response for available implementations that can be used as mitigations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailableImplementationResponse {
    private Long id;
    private String name;
    private String description;
    private Long controlId;
    private String controlCode;
    private String controlName;
    private String status; // PLANNED, IN_PROGRESS, IN_PLACE, RETIRED
    private Boolean isRetired;
    private String ownerName;
    private String relatedAssets;
}

