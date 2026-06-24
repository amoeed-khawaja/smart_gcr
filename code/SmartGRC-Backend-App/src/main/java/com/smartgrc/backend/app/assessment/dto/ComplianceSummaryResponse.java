package com.smartgrc.backend.app.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * UC-M1: Compliance summary report for an assessment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplianceSummaryResponse {
    private Long assessmentId;
    private String assessmentName;
    private String programName;
    private String standardName;
    private Integer totalItems;
    private Integer assessedItems;
    private Integer notAssessedItems;
    private Integer fullyCompliantItems;
    private Integer partiallyCompliantItems;
    private Integer nonCompliantItems;
    private Integer notApplicableItems;
    private Integer compliancePercentage; // 0-100
    private Map<String, Integer> statusBreakdown; // Status -> Count
    private Integer itemsWithExceptions;
    private Integer itemsWithRemediationPlans;
    private Integer itemsRequiringEvidence;
}

