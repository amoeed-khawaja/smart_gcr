package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskTreatmentDecision.TreatmentDecisionApprovalStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

/**
 * UC-R6: Response for treatment decision.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TreatmentDecisionResponse {
    private Long id;
    private Long riskId;
    private TreatmentType treatmentType;
    private String plan;
    private LocalDate dueDate;
    private String justification;
    private Long decidedById;
    private String decidedByName;
    private TreatmentDecisionApprovalStatus approvalStatus;
    private String rejectionReason;
    private String changeRequestDetails;
    private Boolean requiresApproval;
    private List<ProjectLinkResponse> projectLinks;
    private Instant createdAt;
    private Instant updatedAt;
}

