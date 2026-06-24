package com.smartgrc.backend.app.policy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * UC-Y4: Request DTO for policy audience rules.
 */
@Data
public class PolicyAudienceRuleRequest {
    @NotBlank
    private String ruleType; // ROLE_BASED, BUSINESS_UNIT, ALL_USERS, CUSTOM
    
    private List<Long> roleIds; // UC-Y4: Roles that can access
    
    private List<Long> businessUnitIds; // UC-Y4: Business unit IDs
    
    private List<Long> userIds; // UC-Y4: User IDs for custom rules
}

