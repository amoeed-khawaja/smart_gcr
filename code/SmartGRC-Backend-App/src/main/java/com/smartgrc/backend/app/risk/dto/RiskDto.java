package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskImpact;
import com.smartgrc.backend.app.risk.entity.RiskLikelihood;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiskDto {
    private Long id;
    private String code;
    private String title;
    private String description;

    private RiskStatus status;
    private RiskImpact impact;
    private RiskLikelihood likelihood;

    private Integer inherentScore;
    private Integer residualScore;

    private Long categoryId;
    private String categoryName;

    private String ownerUsername;

    private Long relatedPolicyId;
    private String relatedPolicyCode;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

