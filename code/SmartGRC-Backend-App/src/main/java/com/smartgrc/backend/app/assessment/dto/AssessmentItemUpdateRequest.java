package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ComplianceLevel;
import lombok.Data;

@Data
public class AssessmentItemUpdateRequest {

    private Long id;
    private ComplianceLevel complianceLevel;
    private String evidence;
    private String comments;
    
    // UC-M1: Remediation plan for Non-Compliant or Partially Compliant
    private String remediationPlan;
    
    // UC-M1: Justification for Not Applicable or Non-Compliant status
    private String justification;
}
