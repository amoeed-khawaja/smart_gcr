package com.smartgrc.backend.app.integration.dto;

import lombok.Data;
import java.time.Instant;

@Data
public class ApiTokenRequest {
    private String name;
    private String tokenType;
    private String tokenValue;
    private Instant expiresAt;
    private String scopes;
    private Integer rateLimitPerMinute;
}

