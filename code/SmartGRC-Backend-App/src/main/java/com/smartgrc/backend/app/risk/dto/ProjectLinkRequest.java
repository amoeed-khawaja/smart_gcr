package com.smartgrc.backend.app.risk.dto;

import lombok.Data;

/**
 * UC-R6: Request to link a project/action to a risk.
 */
@Data
public class ProjectLinkRequest {
    private String projectName;
    private String description;
    private String projectReference;
    private String status;
    private String owner;
    private String linkUrl;
}

