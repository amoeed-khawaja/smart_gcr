package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.ReviewDecision;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RiskReviewRequest {

    private Long reviewerId;
    private LocalDate reviewDate;

    private ReviewDecision decision;
    private String comments;

    // recommended (optional)
    private Integer recommendedLikelihood;
    private Integer recommendedImpact;
    private RiskStatus recommendedStatus;
    private TreatmentStatus recommendedTreatmentStatus;

    private LocalDate nextReviewDate;

    // if true -> update Risk using recommendations
    private Boolean applyToRisk = false;
}
