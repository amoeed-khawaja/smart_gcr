package com.smartgrc.backend.app.standard.dto;

import lombok.Data;

@Data
public class ImportRequest {
    private String fileName;
    private String description;
    private Boolean dryRun = false;
    private FieldMapping fieldMapping;
    private ImportOptions options;

    @Data
    public static class FieldMapping {
        private String standardName;
        private String standardCode;
        private String standardType;
        private String standardVersion;
        private String standardSource;
        private String standardDescription;
        private String requirementCode;
        private String requirementTitle;
        private String requirementDescription;
        private String requirementCategory;
    }

    @Data
    public static class ImportOptions {
        private Boolean skipDuplicates = true;
        private Boolean createStandardIfNotExists = true;
        private Boolean createControls = false;
    }
}

