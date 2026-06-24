package com.smartgrc.backend.app.policy.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * UC-Y4: Response DTO for policy audience rules.
 */
@Data
@Builder
public class PolicyAudienceRuleResponse {
    private Long id;
    private Long policyVersionId;
    private String ruleType;
    private List<Long> allowedRoleIds;
    private List<String> allowedRoleNames;
    private List<Long> businessUnitIds;
    private List<Long> userIds;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}

