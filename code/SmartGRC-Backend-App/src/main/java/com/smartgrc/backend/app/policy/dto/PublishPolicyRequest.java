package com.smartgrc.backend.app.policy.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * UC-Y1, UC-Y4: Request DTO for publishing policies.
 */
@Data
public class PublishPolicyRequest {
    @NotNull
    private Long policyVersionId;
    
    private List<PolicyAudienceRuleRequest> audienceRules; // UC-Y4: Define audience
    
    private Boolean notifyUsers; // UC-Y4: Send notifications to users
}

