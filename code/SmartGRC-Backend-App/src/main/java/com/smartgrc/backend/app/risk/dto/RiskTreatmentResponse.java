package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class RiskTreatmentResponse {

    private Long riskId;
    private String code;
    private String treatmentPlan;
    private LocalDate treatmentDueDate;
    private TreatmentStatus treatmentStatus;
}
