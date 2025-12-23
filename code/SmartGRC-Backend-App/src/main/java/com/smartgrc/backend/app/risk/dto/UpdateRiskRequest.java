package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskImpact;
import com.smartgrc.backend.app.risk.entity.RiskLikelihood;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRiskRequest {
    private String title;
    private String description;
    private RiskStatus status;
    private RiskImpact impact;
    private RiskLikelihood likelihood;
    private Integer residualScore;
}
