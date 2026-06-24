package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.ProjectLinkType;
import lombok.Data;

@Data
public class ProjectLinkRequest {
    private ProjectLinkType linkType;
    private Long linkedEntityId;
    private String linkedEntityCode;
    private String linkedEntityTitle;
    private String description;
    private String relationshipType;
}

