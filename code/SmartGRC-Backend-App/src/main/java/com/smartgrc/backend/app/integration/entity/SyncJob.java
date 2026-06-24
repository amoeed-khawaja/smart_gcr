package com.smartgrc.backend.app.integration.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-X2: Sync Job - Tracks synchronization operations with external systems
 */
@Entity
@Table(name = "sync_jobs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncJob extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "integration_config_id", nullable = false)
    private IntegrationConfig integrationConfig;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private SyncJobStatus status = SyncJobStatus.PENDING;

    @Column(name = "sync_type", length = 50)
    private String syncType; // PUSH, PULL, BIDIRECTIONAL

    @Column(name = "entity_type", length = 100)
    private String entityType; // RISK, CONTROL, ASSET, etc.

    @Column(name = "records_processed")
    private Integer recordsProcessed = 0;

    @Column(name = "records_successful")
    private Integer recordsSuccessful = 0;

    @Column(name = "records_failed")
    private Integer recordsFailed = 0;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "transaction_log", columnDefinition = "TEXT")
    private String transactionLog; // JSON log of all transactions

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    private Integer maxRetries = 3;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;
}

