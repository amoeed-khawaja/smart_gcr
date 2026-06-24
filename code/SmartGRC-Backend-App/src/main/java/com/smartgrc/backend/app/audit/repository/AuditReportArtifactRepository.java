package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditReportArtifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * UC-U5: Repository for audit report artifacts.
 */
@Repository
public interface AuditReportArtifactRepository extends JpaRepository<AuditReportArtifact, Long> {
}

