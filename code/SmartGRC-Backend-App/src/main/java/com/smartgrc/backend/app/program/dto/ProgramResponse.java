package com.smartgrc.backend.app.program.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class ProgramResponse {
    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
    private String status;
    private LocalDate startDate;
    private String targetMaturity;
    private List<ProgramStandardSummary> standards;

    @Data
    @Builder
    public static class ProgramStandardSummary {
        private Long id;
        private String name;
        private String version;
        private Boolean active;
    }
}
