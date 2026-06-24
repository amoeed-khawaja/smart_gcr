package com.smartgrc.backend.app.policy.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * UC-Y3: Request DTO for review schedule.
 */
@Data
public class ReviewScheduleRequest {
    @NotNull
    private Integer reviewFrequencyMonths; // e.g., 12 for annually
    
    private LocalDate lastReviewDate;
    
    @NotNull
    private LocalDate nextReviewDate;
    
    private Long reviewerId; // Who should review
}

