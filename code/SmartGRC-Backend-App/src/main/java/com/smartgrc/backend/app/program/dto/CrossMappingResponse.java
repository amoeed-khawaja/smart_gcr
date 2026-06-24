package com.smartgrc.backend.app.program.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrossMappingResponse {

    private Long id;
    private Long programId;
    private String programName;
    
    private RequirementSummary sourceRequirement;
    private RequirementSummary targetRequirement;
    
    private String mappingType;
    private String notes;
    private Boolean active;
    
    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequirementSummary {
        private Long id;
        private String code;
        private String title;
        private String description;
        private String category;
        private Long standardId;
        private String standardName;
        private String standardCode;
    }
}

