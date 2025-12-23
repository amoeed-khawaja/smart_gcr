package com.smartgrc.backend.app.risk.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class RiskEffectivenessSummaryDto {

    private Long riskId;
    private String riskCode;

    private Integer inherentScore;
    private String inherentRating;

    private Integer residualScore;
    private String residualRating;

    private Integer averageControlEffectiveness;

    private List<RiskControlEffectivenessDto> controls;
}
