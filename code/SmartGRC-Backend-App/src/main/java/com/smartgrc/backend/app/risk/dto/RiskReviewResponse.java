package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.ReviewDecision;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class RiskReviewResponse {
    private Long id;
    private Long riskId;

    private Long reviewerId;
    private String reviewerName;

    private LocalDate reviewDate;
    private ReviewDecision decision;
    private String comments;

    private Integer inherentScoreSnapshot;
    private Integer residualScoreSnapshot;
    private String inherentRatingSnapshot;
    private String residualRatingSnapshot;

    private Integer recommendedLikelihood;
    private Integer recommendedImpact;
    private RiskStatus recommendedStatus;
    private TreatmentStatus recommendedTreatmentStatus;

    private LocalDate nextReviewDate;
    private Boolean appliedToRisk;
}
