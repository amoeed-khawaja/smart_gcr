package com.smartgrc.backend.app.policy.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * UC-Y2: Response DTO for version differences.
 */
@Data
@Builder
public class VersionDiffResponse {
    private Long id;
    private Long fromVersionId;
    private Integer fromVersionNumber;
    private Long toVersionId;
    private Integer toVersionNumber;
    private String diffContent;
    private String diffType;
    private String changeSummary;
    private Instant createdAt;
}

