package com.smartgrc.backend.app.integration.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-X2: API Token - Authentication tokens for external integrations
 */
@Entity
@Table(name = "api_tokens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiToken extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "integration_config_id", nullable = false)
    private IntegrationConfig integrationConfig;

    @Column(nullable = false, length = 255)
    private String name; // Token name/description

    @Column(name = "token_type", length = 50)
    private String tokenType; // BEARER, API_KEY, BASIC_AUTH, OAUTH2

    @Column(name = "token_value", columnDefinition = "TEXT")
    private String tokenValue; // Encrypted token value

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    @Column(name = "scopes", length = 500)
    private String scopes; // Comma-separated list of permissions/scopes

    @Column(name = "rate_limit_per_minute")
    private Integer rateLimitPerMinute; // Token-specific rate limit
}

