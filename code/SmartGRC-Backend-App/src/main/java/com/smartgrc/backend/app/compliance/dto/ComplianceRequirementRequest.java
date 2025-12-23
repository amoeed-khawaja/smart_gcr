package com.smartgrc.backend.app.compliance.dto;

import lombok.Data;

@Data
public class ComplianceRequirementRequest {
    private String framework;
    private String clauseCode;
    private String title;
    private String description;
    private String region;
    private String domain;
    private Boolean mandatory;
}
