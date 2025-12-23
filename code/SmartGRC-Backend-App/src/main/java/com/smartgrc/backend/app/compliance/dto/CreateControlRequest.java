package com.smartgrc.backend.app.compliance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateControlRequest {

    private String code;
    private String title;
    private String description;

    private Long requirementId;
    private String ownerUsername;
    private Long policyId;
    private Long riskId;

    private Integer effectivenessScore;
    private LocalDate lastTestedDate;
}
