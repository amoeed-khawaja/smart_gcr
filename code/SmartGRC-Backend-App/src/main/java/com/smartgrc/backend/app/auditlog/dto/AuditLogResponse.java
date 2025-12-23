package com.smartgrc.backend.app.auditlog.dto;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        String module,
        String action,
        String objectType,
        String objectLabel,
        String actor,
        String outcome,
        LocalDateTime occurredAt
) {}
