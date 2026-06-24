package com.smartgrc.backend.app.integration.dto;

import com.smartgrc.backend.app.integration.entity.SyncJobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncJobResponse {
    private Long id;
    private Long integrationConfigId;
    private String integrationName;
    private SyncJobStatus status;
    private String syncType;
    private String entityType;
    private Integer recordsProcessed;
    private Integer recordsSuccessful;
    private Integer recordsFailed;
    private Instant startedAt;
    private Instant completedAt;
    private String errorMessage;
    private String transactionLog;
    private Integer retryCount;
    private Instant nextRetryAt;
}

