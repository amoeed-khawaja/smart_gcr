package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * UC-R7: Response for risk review reminders.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskReviewReminderResponse {
    private Long riskId;
    private String riskCode;
    private String riskTitle;
    private String rating; // Current rating (Low/Medium/High/Critical)
    private LocalDate nextReviewDate; // When review is due
    private LocalDate lastReviewDate; // Last review date (if any)
    private Integer daysOverdue; // Days overdue (negative if not yet due)
    private String ownerName;
    private String categoryTitle;
}

