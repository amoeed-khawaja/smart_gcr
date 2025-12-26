package com.smartgrc.backend.app.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@lombok.Builder
public class PolicyVersionDTO {
    private Long id;
    private Long policyId;
    private Integer versionNumber;

    private String code;
    private String title;
    private String description;
    private String status;

    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    private Boolean active;

    // UC-Y1: Enhanced version fields
    private String content;
    private String attachmentPaths;
    private Boolean requiresAcknowledgement;
    private Integer acknowledgementDeadlineDays;
    private Boolean isPublished;
    private Instant publishedAt;
    private Long publishedById;
    private Boolean isArchived;
    private Instant archivedAt;
    private Boolean isRetired;
    private Instant retiredAt;
    private Boolean minorChange;

    private Instant createdAt;
    private Instant updatedAt;
}
