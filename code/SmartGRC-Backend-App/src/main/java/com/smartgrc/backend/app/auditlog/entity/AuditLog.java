package com.smartgrc.backend.app.auditlog.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String module;        // RISK, POLICY, USER, AUDIT
    private String action;        // CREATE, UPDATE, APPROVE, LOGIN
    private String objectType;    // Risk, Policy, User
    private Long objectId;
    private String objectLabel;

    private String actor;         // username
    private String outcome;       // SUCCESS / FAILED

    private String ipAddress;
    private String userAgent;

    @Column(columnDefinition = "TEXT")
    private String details;

    private LocalDateTime occurredAt;
}
