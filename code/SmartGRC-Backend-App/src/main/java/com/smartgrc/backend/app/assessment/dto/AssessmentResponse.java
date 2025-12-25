package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.AssessmentStatus;
import com.smartgrc.backend.app.assessment.entity.ComplianceLevel;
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
public class AssessmentResponse {

    private Long id;
    private String name;
    private String description;

    private Long programId;
    private String programName;

    private Long standardId;
    private String standardName;

    private Long ownerId;
    private String ownerUsername;

    private AssessmentStatus status;
    private LocalDate dueDate;
    private Integer overallScore;

    private Instant createdAt;
    private Instant updatedAt;

    private List<ItemSummary> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ItemSummary {

        private Long id;

        private Long requirementId;
        private String requirementCode;
        private String requirementTitle;

        private Long controlId;
        private String controlCode;
        private String controlName;

        private ComplianceLevel complianceLevel;
        private String evidence;
        private String comments;
        
        // UC-M1: Remediation plan and justification
        private String remediationPlan;
        private String justification;
        private Boolean isMandatory;
        private Boolean evidenceRequired;
    }
}
