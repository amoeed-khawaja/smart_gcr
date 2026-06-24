package com.smartgrc.backend.app.policy.dto;

import lombok.Data;

/**
 * UC-Y1, UC-Y5: Request DTO for policy acknowledgement.
 */
@Data
public class PolicyAcknowledgementRequest {
    private String notes; // Optional notes from user
}

