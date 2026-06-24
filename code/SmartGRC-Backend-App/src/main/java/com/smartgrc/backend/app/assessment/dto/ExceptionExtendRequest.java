package com.smartgrc.backend.app.assessment.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * UC-M4: Request to extend/renew exception.
 */
@Data
public class ExceptionExtendRequest {
    private LocalDate newExpiryDate;
    private String justification; // Reason for extension
}

