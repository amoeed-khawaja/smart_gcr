package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.RiskType;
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

    private String treatmentPlan;
    private LocalDate treatmentDueDate;
    private String treatmentStatus; // or TreatmentStatus enum name as String
}
