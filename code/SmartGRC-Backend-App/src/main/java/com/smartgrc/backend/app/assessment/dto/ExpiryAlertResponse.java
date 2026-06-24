package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.AlertType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * UC-M4: Response for expiry alerts.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpiryAlertResponse {
    private Long id;
    private Long exceptionId;
    private AlertType alertType;
    private LocalDate alertDate;
    private LocalDate expiryDate;
    private Boolean isAcknowledged;
    private Instant acknowledgedAt;
    private Long acknowledgedById;
    private String message;
}

