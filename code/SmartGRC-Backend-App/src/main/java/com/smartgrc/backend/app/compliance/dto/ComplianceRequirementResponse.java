package com.smartgrc.backend.app.compliance.dto;

import lombok.Data;
import java.time.Instant;
import java.util.Set;

@Data
public class ComplianceRequirementResponse {
    private Long id;
    private String framework;
    private String clauseCode;
    private String title;
    private String description;
    private String region;
    private String domain;
    private Boolean mandatory;
    private Integer readinessScore;
    private Set<Long> policyIds;
    private Set<Long> controlIds;
    private Instant createdAt;
    private Instant updatedAt;
}
