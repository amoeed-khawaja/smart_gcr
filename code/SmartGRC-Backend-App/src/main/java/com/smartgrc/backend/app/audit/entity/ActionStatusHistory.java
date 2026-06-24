package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-U4: History of action item status changes.
 */
@Entity
@Table(name = "action_status_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionStatusHistory extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "action_item_id", nullable = false)
    private ActionItem actionItem;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private ActionStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", length = 30, nullable = false)
    private ActionStatus newStatus;

    @Column(name = "previous_progress")
    private Integer previousProgress;

    @Column(name = "new_progress")
    private Integer newProgress;

    @Column(columnDefinition = "TEXT")
    private String notes; // Notes about the status change

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_id")
    private User changedBy; // Who made the change

    private Instant changedAt; // When the change was made
}

