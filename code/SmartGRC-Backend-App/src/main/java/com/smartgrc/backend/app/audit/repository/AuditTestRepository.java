package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-U3: Repository for audit tests.
 */
@Repository
public interface AuditTestRepository extends JpaRepository<AuditTest, Long> {
    List<AuditTest> findByAuditControlId(Long auditControlId);
    List<AuditTest> findByAuditControl_AuditId(Long auditId);
    default List<AuditTest> findByAuditId(Long auditId) {
        return findByAuditControl_AuditId(auditId);
    }
}

