package com.smartgrc.backend.app.compliance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ControlDto {

    private Long id;
    private String code;
    private String title;
    private String description;

    private Long requirementId;
    private String requirementReference;
    private String requirementTitle;

    private String ownerUsername;

    private Long policyId;
    private String policyCode;
    private Long riskId;
    private String riskCode;

    private Integer effectivenessScore;
    private LocalDate lastTestedDate;
}
