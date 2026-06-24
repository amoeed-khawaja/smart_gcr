package com.smartgrc.backend.app.risk.dto;

import lombok.Data;

/**
 * UC-R5: Request to record residual risk assessment.
 */
@Data
public class ResidualAssessmentRequest {
    private Integer likelihood; // Residual likelihood (1-5)
    private Integer impact; // Residual impact (1-5)
    private String notes; // Assessment notes/justification
    private Long assessedById; // Who performed the assessment
    private Boolean forceTreatmentDecision; // If true, requires treatment decision if above appetite
}

