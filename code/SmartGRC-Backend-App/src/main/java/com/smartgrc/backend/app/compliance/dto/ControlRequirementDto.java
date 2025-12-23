package com.smartgrc.backend.app.compliance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ControlRequirementDto {

    private Long id;
    private String reference;
    private String title;
    private String description;
    private Long frameworkId;
    private String frameworkCode;
    private String frameworkName;
}
