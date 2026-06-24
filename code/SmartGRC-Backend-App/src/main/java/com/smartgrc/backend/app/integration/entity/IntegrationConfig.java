package com.smartgrc.backend.app.integration.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-X2: Integration Configuration - External system integration settings
 */
@Entity
@Table(name = "integration_configs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationConfig extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name; // e.g., "Jira Integration", "ServiceNow CMDB"

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private IntegrationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private IntegrationStatus status = IntegrationStatus.INACTIVE;

    @Column(name = "base_url", length = 500)
    private String baseUrl; // Base URL of external system

    @Column(name = "api_version", length = 50)
    private String apiVersion;

    @Column(name = "config_json", columnDefinition = "TEXT")
    private String configJson; // JSON configuration (endpoints, mappings, etc.)

    @Column(name = "sync_direction", length = 50)
    private String syncDirection; // PUSH, PULL, BIDIRECTIONAL

    @Column(name = "sync_frequency_minutes")
    private Integer syncFrequencyMinutes; // How often to sync (null = manual only)

    @Column(name = "last_sync_at")
    private java.time.Instant lastSyncAt;

    @Column(name = "last_sync_status", length = 50)
    private String lastSyncStatus; // SUCCESS, FAILED, PARTIAL

    @Column(name = "last_sync_error", columnDefinition = "TEXT")
    private String lastSyncError;

    @Column(name = "rate_limit_per_minute")
    private Integer rateLimitPerMinute; // Rate limit for API calls
}

