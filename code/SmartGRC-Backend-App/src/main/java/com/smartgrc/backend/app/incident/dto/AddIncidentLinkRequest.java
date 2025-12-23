package com.smartgrc.backend.app.incident.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AddIncidentLinkRequest {
    private Long riskId;
    private Long controlId;
    private String assetReference;
}
