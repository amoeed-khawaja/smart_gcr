package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditReportTemplate;
import com.smartgrc.backend.app.audit.entity.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuditReportTemplateRepository extends JpaRepository<AuditReportTemplate, Long> {
    List<AuditReportTemplate> findByReportTypeAndIsActiveTrue(ReportType reportType);
    
    Optional<AuditReportTemplate> findByReportTypeAndIsDefaultTrueAndIsActiveTrue(ReportType reportType);
    
    List<AuditReportTemplate> findByIsActiveTrue();
}

