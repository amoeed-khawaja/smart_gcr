package com.smartgrc.backend.app.integration.dto;

import com.smartgrc.backend.app.integration.entity.IntegrationStatus;
import com.smartgrc.backend.app.integration.entity.IntegrationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationConfigResponse {
    private Long id;
    private String name;
    private String description;
    private IntegrationType type;
    private IntegrationStatus status;
    private String baseUrl;
    private String apiVersion;
    private String configJson;
    private String syncDirection;
    private Integer syncFrequencyMinutes;
    private Instant lastSyncAt;
    private String lastSyncStatus;
    private String lastSyncError;
    private Integer rateLimitPerMinute;
    private Instant createdAt;
    private Instant updatedAt;
}

