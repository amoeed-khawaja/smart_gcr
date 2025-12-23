package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ComplianceLevel;
import lombok.Data;

@Data
public class AssessmentItemUpdateRequest {

    private Long id;
    private ComplianceLevel complianceLevel;
    private String evidence;
    private String comments;
}
