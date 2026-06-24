package com.smartgrc.backend.app.incident.entity;

import com.smartgrc.backend.app.assessment.entity.AssessmentException;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * UC-I4: Links exceptions to incidents for tracking and lifecycle management.
 */
@Entity
@Table(name = "incident_exception_links")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentExceptionLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exception_id", nullable = false)
    private AssessmentException exception;

    @Column(columnDefinition = "TEXT")
    private String linkageReason; // Why this exception is linked to the incident

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "auto_review_triggered")
    @Builder.Default
    private Boolean autoReviewTriggered = false; // UC-I4: Auto review when incident closed

    @Column(name = "auto_review_date")
    private LocalDateTime autoReviewDate; // When auto review was triggered

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}

