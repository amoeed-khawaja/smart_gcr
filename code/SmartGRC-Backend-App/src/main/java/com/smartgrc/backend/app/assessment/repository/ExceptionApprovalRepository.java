package com.smartgrc.backend.app.assessment.repository;

import com.smartgrc.backend.app.assessment.entity.ExceptionApproval;
import com.smartgrc.backend.app.assessment.entity.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UC-M4: Repository for exception approvals.
 */
@Repository
public interface ExceptionApprovalRepository extends JpaRepository<ExceptionApproval, Long> {
    List<ExceptionApproval> findByExceptionIdOrderByCreatedAtDesc(Long exceptionId);
    Optional<ExceptionApproval> findByExceptionIdAndApprovalStatus(Long exceptionId, ApprovalStatus status);
}

