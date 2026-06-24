package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.TreatmentType;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * UC-R6: Request to create a treatment decision.
 */
@Data
public class TreatmentDecisionRequest {
    private TreatmentType treatmentType;
    private String plan;
    private LocalDate dueDate;
    private String justification;
    private Long decidedById;
    private Boolean submitForApproval; // If true, submit for approval workflow
    private Long approverId; // Optional - who should approve
    private List<ProjectLinkRequest> projectLinks; // Projects/actions if MITIGATE
}

