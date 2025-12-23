package com.smartgrc.backend.app.risk.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RiskControlEffectivenessDto {

    private Long controlId;
    private String controlCode;
    private String controlName;
    private Integer effectivenessScore;
}
