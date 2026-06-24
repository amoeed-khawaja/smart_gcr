package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-M2: Tracks status changes for assessment items.
 */
@Entity
@Table(name = "status_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusHistory extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_item_id", nullable = false)
    private AssessmentItem assessmentItem;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private ComplianceLevel previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", length = 30, nullable = false)
    private ComplianceLevel newStatus;

    @Column(columnDefinition = "TEXT")
    private String rationale; // UC-M2: Rationale for status change

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_id")
    private User changedBy; // Who made the change

    private Instant changedAt; // When the change was made

    @Column(length = 500)
    private String notes; // Additional notes about the change
}

