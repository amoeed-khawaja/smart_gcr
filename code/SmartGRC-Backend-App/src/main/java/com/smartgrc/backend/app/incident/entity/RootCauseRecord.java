package com.smartgrc.backend.app.incident.entity;

import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * UC-I3: Root cause analysis record linked to incidents.
 */
@Entity
@Table(name = "root_cause_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RootCauseRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String rootCauseAnalysis; // Detailed RCA

    @Column(length = 50)
    @Builder.Default
    private String status = "PENDING"; // PENDING, COMPLETED, PENDING_VENDOR

    @Column(columnDefinition = "TEXT")
    private String vendorNotes; // UC-I3: Notes if RCA pending external vendor

    @Column(name = "follow_up_date")
    private LocalDateTime followUpDate; // UC-I3: Follow-up date for pending RCA

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}

