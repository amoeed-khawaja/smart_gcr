package com.smartgrc.backend.app.control.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Request DTO to map a Control to StandardRequirements (optionally within a Program).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ControlMappingRequest {

    private Long programId;                 // optional
    private Set<Long> standardRequirementIds;
}
