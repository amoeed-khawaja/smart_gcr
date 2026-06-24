package com.smartgrc.backend.app.importexport.dto;

import com.smartgrc.backend.app.importexport.entity.ImportJobStatus;
import com.smartgrc.backend.app.importexport.entity.ImportType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportJobResponse {
    private Long id;
    private ImportType importType;
    private ImportJobStatus status;
    private Long requestedById;
    private String requestedByUsername;
    private String fileName;
    private Long fileSize;
    private Integer totalRows;
    private Integer processedRows;
    private Integer successfulRows;
    private Integer failedRows;
    private String columnMapping;
    private Instant startedAt;
    private Instant completedAt;
    private String errorMessage;
    private String resultSummary;
    private String errorFilePath;
    private Boolean allowsRollback;
    private Instant createdAt;
    private Instant updatedAt;
}

