package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.FindingStatus;
import com.smartgrc.backend.app.audit.entity.NonconformityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AuditFindingRequest {

    @NotBlank
    private String referenceCode;

    private String clauseRef;

    @NotNull
    private NonconformityType type;

    private FindingStatus status;

    private String statement;
    private String rootCause;
    private String correctiveAction;
    private String correctiveActionPlan;

    private LocalDate targetClosureDate;
    private LocalDate actualClosureDate;

    private Long controlId;
    private Long complianceRequirementId;
    private Long policyId;
    private Long riskId;
}
