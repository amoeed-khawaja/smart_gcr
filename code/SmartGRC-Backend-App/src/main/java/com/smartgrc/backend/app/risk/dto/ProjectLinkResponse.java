package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-R6: Response for project link.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectLinkResponse {
    private Long id;
    private Long riskId;
    private Long treatmentDecisionId;
    private String projectName;
    private String description;
    private String projectReference;
    private String status;
    private String owner;
    private String linkUrl;
    private Instant createdAt;
    private Instant updatedAt;
}

