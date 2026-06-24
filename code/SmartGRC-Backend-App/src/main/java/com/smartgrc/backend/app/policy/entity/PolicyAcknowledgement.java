package com.smartgrc.backend.app.policy.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/**
 * UC-Y1, UC-Y5: Tracks user acknowledgements for policies.
 */
@Entity
@Table(name = "policy_acknowledgements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyAcknowledgement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_version_id", nullable = false)
    private PolicyVersion policyVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "acknowledged_at", nullable = false)
    private Instant acknowledgedAt; // UC-Y5: Timestamp of acknowledgement

    @Column(name = "acknowledged_version_number", nullable = false)
    private Integer acknowledgedVersionNumber; // UC-Y5: Version number acknowledged

    @Column(name = "acknowledgement_deadline")
    private LocalDate acknowledgementDeadline; // UC-Y5: Deadline for acknowledgement

    @Column(name = "is_overdue")
    @Builder.Default
    private Boolean isOverdue = false; // UC-Y5: Overdue flag

    @Column(name = "reminder_sent")
    @Builder.Default
    private Boolean reminderSent = false; // UC-Y5: Reminder sent flag

    @Column(name = "last_reminder_sent_at")
    private Instant lastReminderSentAt; // UC-Y5: Last reminder timestamp

    @Column(columnDefinition = "TEXT")
    private String notes; // Optional notes from user

    @PrePersist
    public void onCreate() {
        if (this.acknowledgedAt == null) {
            this.acknowledgedAt = Instant.now();
        }
    }
}

