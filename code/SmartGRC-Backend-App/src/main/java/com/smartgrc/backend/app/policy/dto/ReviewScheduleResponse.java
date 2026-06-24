package com.smartgrc.backend.app.policy.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

/**
 * UC-Y3: Response DTO for review schedule.
 */
@Data
@Builder
public class ReviewScheduleResponse {
    private Long id;
    private Long policyId;
    private String policyTitle;
    private Integer reviewFrequencyMonths;
    private LocalDate lastReviewDate;
    private LocalDate nextReviewDate;
    private String reviewStatus;
    private Long reviewerId;
    private String reviewerUsername;
    private Boolean isOverdue;
    private Boolean escalationSent;
    private Instant createdAt;
    private Instant updatedAt;
}

