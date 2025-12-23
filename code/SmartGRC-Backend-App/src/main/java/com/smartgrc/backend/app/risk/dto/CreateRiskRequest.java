package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskImpact;
import com.smartgrc.backend.app.risk.entity.RiskLikelihood;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRiskRequest {
    private String code;
    private String title;
    private String description;
    private Long categoryId;
    private String ownerUsername;
    private Long relatedPolicyId; // optional
    private RiskImpact impact;
    private RiskLikelihood likelihood;
}
