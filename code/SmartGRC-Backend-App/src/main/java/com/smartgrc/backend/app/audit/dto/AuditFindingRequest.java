package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.FindingSeverity;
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

    // UC-U1, UC-U3: Standardized severity
    private FindingSeverity severity; // CRITICAL, HIGH, MEDIUM, LOW

    private FindingStatus status;

    private String statement;
    private String rootCause;
    private String correctiveAction;
    private String correctiveActionPlan;

    // UC-U1: Recommendation
    private String recommendation;

    private LocalDate targetClosureDate;
    private LocalDate actualClosureDate;

    private Long controlId;
    private Long complianceRequirementId;
    private Long policyId;
    private Long riskId;
    private Long auditTestId; // UC-U3: Link to audit test

    // UC-U1: Management review/sign-off for high severity
    private Long reviewedById; // Management reviewer user ID
    private String reviewComments; // Review comments
}
