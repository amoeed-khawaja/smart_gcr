package com.smartgrc.backend.app.auditlog.service;

import com.smartgrc.backend.app.auditlog.entity.AuditLog;

public interface AuditLogService {

    void log(
            String module,
            String action,
            String objectType,
            Long objectId,
            String objectLabel,
            String outcome,
            String details
    );
}
