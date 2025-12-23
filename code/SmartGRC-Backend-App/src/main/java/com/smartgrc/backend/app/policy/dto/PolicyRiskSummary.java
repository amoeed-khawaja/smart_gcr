package com.smartgrc.backend.app.policy.dto;

import com.smartgrc.backend.app.risk.entity.RiskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyRiskSummary {
    private Long id;
    private String code;
    private String title;
    private String category;
    private RiskStatus status;
    private Integer inherentScore;
    private Integer residualScore;
}
