package com.smartgrc.backend.app.auditlog.controller;

import com.smartgrc.backend.app.auditlog.entity.AuditLog;
import com.smartgrc.backend.app.auditlog.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
public class AuditLogController {

    private final AuditLogRepository repository;

    @GetMapping
    public Page<AuditLog> getAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
}
