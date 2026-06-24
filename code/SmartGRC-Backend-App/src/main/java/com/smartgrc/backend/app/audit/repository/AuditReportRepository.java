package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditReport;
import com.smartgrc.backend.app.audit.entity.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-U5: Repository for audit reports.
 */
@Repository
public interface AuditReportRepository extends JpaRepository<AuditReport, Long> {
    List<AuditReport> findByAuditId(Long auditId);
    List<AuditReport> findByStatus(ReportStatus status);
}

