package com.smartgrc.backend.app.system.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-Z1: Config Change Log - Audit trail for system setting changes
 */
@Entity
@Table(name = "config_change_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigChangeLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "setting_id")
    private SystemSetting setting;

    @Column(name = "setting_key", nullable = false, length = 255)
    private String settingKey; // Denormalized for querying

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_id")
    private User changedBy;

    @Column(name = "change_reason", columnDefinition = "TEXT")
    private String changeReason; // Why the change was made

    @Column(name = "requires_restart")
    private Boolean requiresRestart = false;

    @Column(name = "restart_applied")
    private Boolean restartApplied = false; // Whether restart was performed
}

