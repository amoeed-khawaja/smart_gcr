package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

/**
 * UC-M4: Alerts for expired or expiring exceptions.
 */
@Entity
@Table(name = "expiry_alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpiryAlert extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exception_id", nullable = false)
    private AssessmentException exception;

    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type", length = 30, nullable = false)
    private AlertType alertType; // EXPIRING_SOON, EXPIRED, RENEWAL_REQUIRED

    @Column(name = "alert_date", nullable = false)
    private LocalDate alertDate; // When alert was triggered

    @Column(name = "expiry_date")
    private LocalDate expiryDate; // Exception expiry date

    @Column(name = "is_acknowledged")
    private Boolean isAcknowledged = false; // Whether alert has been acknowledged

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @Column(name = "acknowledged_by_id")
    private Long acknowledgedById; // Who acknowledged the alert

    @Column(length = 500)
    private String message; // Alert message
}

