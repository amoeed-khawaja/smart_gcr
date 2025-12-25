package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.RiskType;
import com.smartgrc.backend.app.risk.entity.TreatmentType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class RiskResponse {

    private Long id;
    private String code;
    private String title;
    private String description;

    private String categoryTitle;   // from RiskCategory.title
    private RiskType type;
    private RiskStatus status;

    private Integer likelihood;
    private Integer impact;
    private Integer inherentScore;
    private Integer residualScore;
    private String inherentRating;
    private String residualRating;

    private String ownerName;
    private String reviewerName;

    // UC-R1: Enhanced fields
    private String scenario;
    private String cause;
    private String consequence;
    private String relatedAssets;
    private TreatmentType treatmentType;
    private LocalDate nextReviewDate;
    private Integer reviewFrequencyMonths;
    private Integer riskAppetiteThreshold;

    private String treatmentPlan;
    private LocalDate treatmentDueDate;
    private String treatmentStatus; // or TreatmentStatus enum name as String

    // UC-R2: Close/Archive fields
    private String closeRationale;
    private Boolean isArchived;
    private LocalDate archivedDate;
}
