package com.smartgrc.backend.app.risk.dto;

import lombok.Data;

/**
 * UC-R1: Request to add a mitigation (control or implementation) to a risk.
 */
@Data
public class RiskMitigationRequest {
    private Long controlId; // Optional: link a control
    private Long implementationId; // Optional: link an implementation
    private String description; // How this mitigation addresses the risk
    private Integer effectiveness; // 1-100, optional
}

