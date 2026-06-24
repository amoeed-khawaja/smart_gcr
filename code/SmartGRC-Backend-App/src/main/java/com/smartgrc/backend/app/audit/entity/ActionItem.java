package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * UC-U4: Corrective actions/remediation items from audit findings.
 */
@Entity
@Table(name = "action_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionItem extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "finding_id", nullable = false)
    private AuditFinding finding; // Link to finding

    @Column(nullable = false, length = 200)
    private String title; // Action title

    @Column(columnDefinition = "TEXT")
    private String description; // Action description

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private ActionStatus status = ActionStatus.OPEN; // UC-U4: Action status

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner; // UC-U4: Action owner (mandatory)

    private LocalDate dueDate; // UC-U4: Due date

    private LocalDate completedDate; // When action was completed

    @Column(name = "progress_percentage")
    private Integer progressPercentage = 0; // UC-U4: Progress tracking (0-100)

    @Column(columnDefinition = "TEXT")
    private String progressNotes; // Progress notes

    // UC-U4: Link to improvement projects
    @Column(length = 200)
    private String projectReference; // Link to improvement project

    // UC-U4: Auditor verification (configurable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_id")
    private User verifiedBy; // Auditor who verified closure

    private java.time.Instant verifiedAt; // When verified

    @Column(name = "requires_verification")
    private Boolean requiresVerification = false; // UC-U4: Whether closure requires auditor verification

    // UC-U4: Status history
    @OneToMany(mappedBy = "actionItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ActionStatusHistory> statusHistory = new HashSet<>();
}

