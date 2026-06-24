package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskCategory;
import com.smartgrc.backend.app.risk.entity.RiskType;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class RiskRequest {

    private String code;
    private String title;
    private String description;

    // UC-R1: Enhanced risk details
    private String scenario;
    private String cause;
    private String consequence;
    private String relatedAssets;

    private Long categoryId; // Changed from RiskCategory to Long for easier frontend integration
    private RiskType type;
    private RiskStatus status;        // optional on create, default OPEN if null

    private Integer likelihood;       // 1–5
    private Integer impact;           // 1–5

    private Long ownerId; // UC-R2: Mandatory
    private Long reviewerId;

    private List<Long> controlIds;

    private String treatmentPlan;
    private LocalDate treatmentDueDate;
    private TreatmentStatus treatmentStatus; // defaults to NOT_STARTED if null
}
