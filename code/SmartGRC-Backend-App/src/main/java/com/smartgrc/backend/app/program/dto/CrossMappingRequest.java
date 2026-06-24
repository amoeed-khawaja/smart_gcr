package com.smartgrc.backend.app.program.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrossMappingRequest {

    @NotNull(message = "Source requirement ID is required")
    private Long sourceRequirementId;

    @NotNull(message = "Target requirement ID is required")
    private Long targetRequirementId;

    private String mappingType; // EQUIVALENT, SIMILAR, RELATED, SUBSET, SUPERSET

    private String notes;
}

