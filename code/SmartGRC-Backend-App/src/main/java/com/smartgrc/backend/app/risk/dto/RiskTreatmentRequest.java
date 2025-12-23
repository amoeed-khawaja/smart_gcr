package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RiskTreatmentRequest {

    private String treatmentPlan;
    private LocalDate treatmentDueDate;
    private TreatmentStatus treatmentStatus;
}
