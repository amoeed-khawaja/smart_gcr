package com.smartgrc.backend.app.auditlog.service;

import com.smartgrc.backend.app.auditlog.entity.AuditLog;
import com.smartgrc.backend.app.auditlog.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository repository;
    private final HttpServletRequest request;

    @Override
    public void log(
            String module,
            String action,
            String objectType,
            Long objectId,
            String objectLabel,
            String outcome,
            String details
    ) {
        AuditLog log = AuditLog.builder()
                .module(module)
                .action(action)
                .objectType(objectType)
                .objectId(objectId)
                .objectLabel(objectLabel)
                .actor(getCurrentUsername())
                .outcome(outcome)
                .ipAddress(request.getRemoteAddr())
                .userAgent(request.getHeader("User-Agent"))
                .details(details)
                .occurredAt(LocalDateTime.now())
                .build();

        repository.save(log);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return "SYSTEM";
        Object principal = auth.getPrincipal();
        if (principal == null) return "SYSTEM";
        return principal.toString();
    }
}
