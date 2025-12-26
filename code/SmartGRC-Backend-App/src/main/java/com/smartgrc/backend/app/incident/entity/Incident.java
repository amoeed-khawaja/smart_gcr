package com.smartgrc.backend.app.incident.entity;

import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "incidents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 250)
    private String title;

    @Column(length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentType type;

    @Column(length = 200)
    private String impact; // e.g. "Data", "Availability", "Financial", etc.

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentStatus status;

    // When it happened vs when we discovered/logged it
    private LocalDateTime occurrenceDateTime;
    private LocalDateTime discoveryDateTime;
    private LocalDateTime discoveredAt;
    private LocalDateTime resolvedAt;

    private LocalDateTime resolutionDateTime;

    // Who created the record in the system
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    // Who reported the incident (can be same or different from createdBy)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    // Overall incident manager
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User incidentManager;

    // Current assignee / owner handling the incident
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @Column(length = 2000)
    private String resolutionSummary;

    @Column(length = 2000)
    private String rootCause;

    @Column(length = 2000)
    private String postMortemSummary;

    // UC-I1: Enhanced fields
    @Column(columnDefinition = "TEXT")
    private String affectedAssets; // Comma-separated or JSON list of affected assets
    
    @Column(columnDefinition = "TEXT")
    private String containmentActions; // Containment actions taken
    
    @Column(name = "requires_regulatory_notification")
    private Boolean requiresRegulatoryNotification = false; // UC-I1: Regulatory notification tracking
    
    @Column(name = "regulatory_notification_deadline")
    private LocalDateTime regulatoryNotificationDeadline; // UC-I1: Deadline for notification
    
    @Column(name = "regulatory_notification_sent")
    private Boolean regulatoryNotificationSent = false; // UC-I1: Whether notification was sent
    
    @Column(name = "regulatory_notification_date")
    private LocalDateTime regulatoryNotificationDate; // UC-I1: When notification was sent
    
    @Column(name = "requires_sign_off")
    private Boolean requiresSignOff = false; // UC-I1: Critical closure requires sign-off
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "signed_off_by_id")
    private User signedOffBy; // UC-I1: Who signed off on closure
    
    @Column(name = "signed_off_at")
    private LocalDateTime signedOffAt; // UC-I1: When sign-off occurred
    
    @Column(name = "is_false_positive")
    private Boolean isFalsePositive = false; // UC-I1: Alternate flow - false positive
    
    @Column(name = "is_major_incident")
    private Boolean isMajorIncident = false; // UC-I1: Major incident escalation
    
    @Column(name = "escalated_to_management")
    private Boolean escalatedToManagement = false; // UC-I1: Escalation flag
    
    @Column(name = "priority")
    private String priority; // UC-I1: Priority (e.g., P1, P2, P3, P4)
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;

        if (this.status == null) {
            this.status = IncidentStatus.NEW;
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
