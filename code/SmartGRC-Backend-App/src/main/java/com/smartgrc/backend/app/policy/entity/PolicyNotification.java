package com.smartgrc.backend.app.policy.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-Y4: Notifications sent to users about policy publications.
 */
@Entity
@Table(name = "policy_notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_version_id", nullable = false)
    private PolicyVersion policyVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient; // End User who should be notified

    @Column(name = "notification_type", length = 50, nullable = false)
    private String notificationType; // POLICY_PUBLISHED, ACKNOWLEDGEMENT_REQUIRED, ACKNOWLEDGEMENT_REMINDER, REVIEW_DUE

    @Column(name = "subject", length = 500)
    private String subject; // Notification subject

    @Column(columnDefinition = "TEXT")
    private String message; // Notification message

    @Column(name = "sent_at")
    private Instant sentAt; // When notification was sent

    @Column(name = "read_at")
    private Instant readAt; // When user read the notification

    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        if (this.sentAt == null) {
            this.sentAt = Instant.now();
        }
    }
}

