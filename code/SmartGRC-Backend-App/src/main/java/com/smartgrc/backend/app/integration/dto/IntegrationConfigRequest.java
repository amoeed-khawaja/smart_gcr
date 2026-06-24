package com.smartgrc.backend.app.integration.dto;

import com.smartgrc.backend.app.integration.entity.IntegrationType;
import lombok.Data;

@Data
public class IntegrationConfigRequest {
    private String name;
    private String description;
    private IntegrationType type;
    private String baseUrl;
    private String apiVersion;
    private String configJson;
    private String syncDirection;
    private Integer syncFrequencyMinutes;
    private Integer rateLimitPerMinute;
}

