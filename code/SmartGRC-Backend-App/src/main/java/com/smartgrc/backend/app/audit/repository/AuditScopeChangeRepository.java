package com.smartgrc.backend.app.audit.repository;

import com.smartgrc.backend.app.audit.entity.AuditScopeChange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditScopeChangeRepository extends JpaRepository<AuditScopeChange, Long> {
    List<AuditScopeChange> findByAuditIdOrderByRequestedAtDesc(Long auditId);
    
    List<AuditScopeChange> findByStatus(AuditScopeChange.ScopeChangeStatus status);
    
    List<AuditScopeChange> findByApproverIdAndStatus(Long approverId, AuditScopeChange.ScopeChangeStatus status);
}

