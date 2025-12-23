package com.smartgrc.backend.app.standard.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StandardResponse {
    private Long id;
    private String name;
    private String type;          // e.g. "EXTERNAL", "INTERNAL"
    private String version;
    private String source;
    private String description;
    private boolean active;
    private List<RequirementSummary> requirements;

    @Data
    @Builder
    public static class RequirementSummary {
        private Long id;
        private String code;
        private String title;
        private String category;
    }

    // Used for summary lists (e.g., dropdowns, overviews)
    @Data
    @Builder
    public static class StandardSummary {
        private Long id;
        private String name;
        private String type;      // enum name as String
        private String version;
        private boolean active;
    }
}
