package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditFinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditFindingRepository extends JpaRepository<AuditFinding, Long> {

    List<AuditFinding> findByAuditId(Long auditId);
}
