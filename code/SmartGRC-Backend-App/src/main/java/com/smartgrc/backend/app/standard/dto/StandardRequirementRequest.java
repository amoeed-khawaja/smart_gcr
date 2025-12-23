package com.smartgrc.backend.app.standard.dto;

import lombok.Data;

@Data
public class StandardRequirementRequest {
    private String code;        // external ID (e.g. A.5.1)
    private String title;
    private String description;
    private String category;
}
