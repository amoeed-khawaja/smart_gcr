package com.smartgrc.backend.app.integration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiTokenResponse {
    private Long id;
    private Long integrationConfigId;
    private String name;
    private String tokenType;
    private Instant expiresAt;
    private Boolean isActive;
    private Instant lastUsedAt;
    private String scopes;
    private Integer rateLimitPerMinute;
    private Instant createdAt;
    private Instant updatedAt;
}

