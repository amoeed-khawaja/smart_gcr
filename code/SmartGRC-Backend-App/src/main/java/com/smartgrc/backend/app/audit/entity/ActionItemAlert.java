package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-U4: Tracks alerts for overdue action items.
 */
@Entity
@Table(name = "action_item_alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionItemAlert extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "action_item_id", nullable = false)
    private ActionItem actionItem;

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    private AlertType alertType; // OVERDUE, APPROACHING_DUE_DATE, ESCALATION

    @Column(length = 500)
    private String message; // Alert message

    @Enumerated(EnumType.STRING)
    @Column(length = 50, nullable = false)
    @Builder.Default
    private AlertStatus status = AlertStatus.ACTIVE; // ACTIVE, ACKNOWLEDGED, RESOLVED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id")
    private User recipient; // Who should receive the alert

    private Instant triggeredAt; // When alert was triggered
    private Instant acknowledgedAt; // When alert was acknowledged
    private Instant resolvedAt; // When alert was resolved

    @Column(columnDefinition = "TEXT")
    private String resolutionNotes; // Notes on how alert was resolved

    /**
     * UC-U4: Alert type enum.
     */
    public enum AlertType {
        OVERDUE,                    // Action item is past due date
        APPROACHING_DUE_DATE,      // Action item is approaching due date (e.g., 7 days before)
        ESCALATION                 // Escalation to management
    }

    /**
     * UC-U4: Alert status enum.
     */
    public enum AlertStatus {
        ACTIVE,
        ACKNOWLEDGED,
        RESOLVED
    }
}

