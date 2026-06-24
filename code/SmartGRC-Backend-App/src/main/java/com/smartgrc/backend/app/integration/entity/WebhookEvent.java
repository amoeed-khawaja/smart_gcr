package com.smartgrc.backend.app.integration.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-X2: Webhook Event - Incoming webhook events from external systems
 */
@Entity
@Table(name = "webhook_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "integration_config_id")
    private IntegrationConfig integrationConfig;

    @Column(name = "event_type", length = 100)
    private String eventType; // e.g., "risk.created", "control.updated"

    @Column(name = "source_system", length = 255)
    private String sourceSystem; // External system that sent the webhook

    @Column(name = "payload", columnDefinition = "TEXT")
    private String payload; // JSON payload from webhook

    @Column(name = "headers", columnDefinition = "TEXT")
    private String headers; // JSON headers

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "status", length = 50)
    private String status; // RECEIVED, PROCESSED, FAILED, IGNORED

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "correlation_id", length = 255)
    private String correlationId; // For tracking related events
}

