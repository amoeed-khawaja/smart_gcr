package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.FindingSeverity;
import com.smartgrc.backend.app.audit.entity.FindingStatus;
import com.smartgrc.backend.app.audit.entity.NonconformityType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditFindingResponse {

    private Long id;
    private Long auditId;

    private String referenceCode;
    private String clauseRef;

    private NonconformityType type;
    private FindingSeverity severity; // UC-U1, UC-U3: Standardized severity
    private FindingStatus status;

    private String statement;
    private String rootCause;
    private String correctiveAction;
    private String correctiveActionPlan;
    private String recommendation; // UC-U1: Recommendation

    private Long auditTestId; // UC-U3: Link to audit test

    private LocalDate targetClosureDate;
    private LocalDate actualClosureDate;

    private Long controlId;
    private String controlCode;

    private Long complianceRequirementId;
    private String complianceClauseCode;

    private Long policyId;
    private String policyCode;

    private Long riskId;
    private String riskCode;

    private List<AuditEvidenceSummary> evidence;

    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuditEvidenceSummary {
        private Long id;
        private String title;
        private String evidenceType;
        private String location;
    }
}
