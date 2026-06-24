package com.smartgrc.backend.app.standard.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ImportValidationResponse {
    private Boolean isValid;
    private Integer totalRows;
    private Integer validRows;
    private Integer invalidRows;
    private List<ValidationError> errors;
    private List<String> detectedColumns;
    private ImportRequest.FieldMapping suggestedMapping;

    @Data
    @Builder
    public static class ValidationError {
        private Integer rowNumber;
        private String column;
        private String message;
        private String severity; // ERROR, WARNING
    }
}

