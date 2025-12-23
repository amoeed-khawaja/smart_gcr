package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditEvidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditEvidenceRepository extends JpaRepository<AuditEvidence, Long> {

    List<AuditEvidence> findByFindingId(Long findingId);
}
