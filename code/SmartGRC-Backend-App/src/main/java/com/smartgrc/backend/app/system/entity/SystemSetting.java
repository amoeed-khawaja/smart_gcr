package com.smartgrc.backend.app.system.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-Z1: System Setting - Global system configuration settings
 */
@Entity
@Table(name = "system_settings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemSetting extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "`key`", nullable = false, unique = true, length = 255)
    private String key; // e.g., "risk.matrix.scale", "audit.retention.days"

    @Column(name = "value", columnDefinition = "TEXT")
    private String value; // Setting value (can be JSON for complex settings)

    @Column(length = 500)
    private String description;

    @Column(name = "category", length = 100)
    private String category; // e.g., "RISK", "AUDIT", "NOTIFICATION", "GENERAL"

    @Column(name = "data_type", length = 50)
    private String dataType; // STRING, NUMBER, BOOLEAN, JSON, DATE

    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;

    @Column(name = "is_encrypted")
    private Boolean isEncrypted = false; // For sensitive settings (passwords, tokens)

    @Column(name = "requires_restart")
    private Boolean requiresRestart = false;

    @Column(name = "requires_super_admin")
    private Boolean requiresSuperAdmin = false; // Only SUPER_ADMIN can modify

    @Column(name = "validation_rule", columnDefinition = "TEXT")
    private String validationRule; // JSON validation rules

    @Column(name = "is_active")
    private Boolean isActive = true;
}

