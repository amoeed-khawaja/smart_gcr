package com.smartgrc.backend.app.incident.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class IncidentLinkDto {
    private Long id;
    private Long incidentId;
    private Long riskId;
    private String riskCode;
    private Long controlId;
    private String controlCode;
    private String assetReference;
}
