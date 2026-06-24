package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.AssessmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-R3: Response for risk assessments.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskAssessmentResponse {
    private Long id;
    private Long riskId;
    private AssessmentType assessmentType;
    private Long assessedById;
    private String assessedByName;
    private Integer likelihood;
    private Integer impact;
    private Integer score;
    private String rating;
    private Integer heatmapX;
    private Integer heatmapY;
    private String methodologyVersion;
    private String notes;
    private String matrixConfigSnapshot;
    private Instant assessedAt;
}

