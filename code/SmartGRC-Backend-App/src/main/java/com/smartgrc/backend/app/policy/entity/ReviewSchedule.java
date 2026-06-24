package com.smartgrc.backend.app.policy.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.Instant;

/**
 * UC-Y3: Policy review schedule and tracking.
 */
@Entity
@Table(name = "review_schedules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @Column(name = "review_frequency_months", nullable = false)
    private Integer reviewFrequencyMonths; // UC-Y3: Review frequency (e.g., 12 for annually)

    @Column(name = "last_review_date")
    private LocalDate lastReviewDate; // Last review completion date

    @Column(name = "next_review_date", nullable = false)
    private LocalDate nextReviewDate; // UC-Y3: Next review due date

    @Column(name = "review_status", length = 50)
    @Builder.Default
    private String reviewStatus = "PENDING"; // PENDING, IN_PROGRESS, COMPLETED, OVERDUE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer; // Who should review

    @Column(name = "is_overdue")
    @Builder.Default
    private Boolean isOverdue = false; // UC-Y3: Overdue review flag

    @Column(name = "escalation_sent")
    @Builder.Default
    private Boolean escalationSent = false; // UC-Y3: Escalation sent flag

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = Instant.now();
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }
}

