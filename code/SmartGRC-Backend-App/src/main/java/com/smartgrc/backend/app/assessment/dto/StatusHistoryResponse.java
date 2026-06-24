package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ComplianceLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-M2: Response for status history.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusHistoryResponse {
    private Long id;
    private Long assessmentItemId;
    private ComplianceLevel previousStatus;
    private ComplianceLevel newStatus;
    private String rationale;
    private Long changedById;
    private String changedByName;
    private Instant changedAt;
    private String notes;
}

