package com.smartgrc.backend.app.control.repository;

import com.smartgrc.backend.app.control.entity.ControlApproval;
import com.smartgrc.backend.app.control.entity.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UC-C4: Repository for control and implementation approvals.
 */
@Repository
public interface ControlApprovalRepository extends JpaRepository<ControlApproval, Long> {

    List<ControlApproval> findByControlId(Long controlId);

    List<ControlApproval> findByImplementationId(Long implementationId);

    List<ControlApproval> findByStatus(ApprovalStatus status);

    Optional<ControlApproval> findByControlIdAndStatus(Long controlId, ApprovalStatus status);

    Optional<ControlApproval> findByImplementationIdAndStatus(Long implementationId, ApprovalStatus status);

    List<ControlApproval> findByApproverId(Long approverId);

    List<ControlApproval> findByRequestedById(Long requestedById);
}

