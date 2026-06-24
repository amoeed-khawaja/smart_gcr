package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditEngagement;
import com.smartgrc.backend.app.audit.entity.EngagementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-U2: Repository for audit engagements.
 */
@Repository
public interface AuditEngagementRepository extends JpaRepository<AuditEngagement, Long> {
    List<AuditEngagement> findByOwnerId(Long ownerId);
    List<AuditEngagement> findByStatus(EngagementStatus status);
}

