package com.smartgrc.backend.app.policy.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

/**
 * UC-Y1, UC-Y5: Response DTO for policy acknowledgement.
 */
@Data
@Builder
public class PolicyAcknowledgementResponse {
    private Long id;
    private Long policyVersionId;
    private String policyTitle;
    private Integer policyVersionNumber;
    private Long userId;
    private String userUsername;
    private Instant acknowledgedAt;
    private Integer acknowledgedVersionNumber;
    private LocalDate acknowledgementDeadline;
    private Boolean isOverdue;
    private Boolean reminderSent;
    private Instant lastReminderSentAt;
    private String notes;
}

