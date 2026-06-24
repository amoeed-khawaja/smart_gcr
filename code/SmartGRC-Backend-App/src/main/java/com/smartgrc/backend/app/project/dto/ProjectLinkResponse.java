package com.smartgrc.backend.app.project.dto;

import com.smartgrc.backend.app.project.entity.ProjectLinkType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectLinkResponse {
    private Long id;
    private Long projectId;
    private ProjectLinkType linkType;
    private Long linkedEntityId;
    private String linkedEntityCode;
    private String linkedEntityTitle;
    private String description;
    private String relationshipType;
    private Instant createdAt;
    private Instant updatedAt;
}

