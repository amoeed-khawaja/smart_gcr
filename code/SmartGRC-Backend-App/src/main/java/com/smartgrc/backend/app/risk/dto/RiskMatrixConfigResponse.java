package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC-R3: Response for risk matrix configuration.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskMatrixConfigResponse {
    private Long id;
    private String name;
    private String version;
    private Boolean isActive;
    private Integer likelihoodScaleMin;
    private Integer likelihoodScaleMax;
    private Integer impactScaleMin;
    private Integer impactScaleMax;
    private Integer criticalThresholdMin;
    private Integer highThresholdMin;
    private Integer mediumThresholdMin;
    private String matrixDefinition;
    private String description;
}

