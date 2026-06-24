package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-U1: Repository for audit controls.
 */
@Repository
public interface AuditControlRepository extends JpaRepository<AuditControl, Long> {
    List<AuditControl> findByAuditId(Long auditId);
    List<AuditControl> findByAuditIdAndIsInScopeTrue(Long auditId);
    boolean existsByAuditIdAndControlId(Long auditId, Long controlId);
    java.util.Optional<AuditControl> findByAuditIdAndControlId(Long auditId, Long controlId);
}

