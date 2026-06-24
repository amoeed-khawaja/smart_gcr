package com.smartgrc.backend.app.standard.dto;

import com.smartgrc.backend.app.standard.entity.ImportJob;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ImportResponse {
    private Long id;
    private ImportJob.ImportType type;
    private ImportJob.ImportStatus status;
    private Long requestedBy;
    private String fileName;
    private String description;
    private Integer totalRows;
    private Integer successfulRows;
    private Integer failedRows;
    private Boolean dryRun;
    private LocalDateTime createdAt;
    private List<ImportRowResponse> rows;
    private String errorMessage;

    @Data
    @Builder
    public static class ImportRowResponse {
        private Long id;
        private Integer rowNumber;
        private ImportRowStatus status;
        private String errorMessage;
        private Long createdEntityId;
        private String createdEntityType;
    }

    public enum ImportRowStatus {
        PENDING,
        VALID,
        INVALID,
        PROCESSED,
        FAILED,
        SKIPPED
    }
}

