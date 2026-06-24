package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskTreatmentApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UC-R6: Repository for risk treatment approvals.
 */
@Repository
public interface RiskTreatmentApprovalRepository extends JpaRepository<RiskTreatmentApproval, Long> {

    Optional<RiskTreatmentApproval> findByRiskIdAndStatus(Long riskId, RiskTreatmentApproval.TreatmentApprovalStatus status);

    List<RiskTreatmentApproval> findByRiskIdOrderByRequestedAtDesc(Long riskId);

    List<RiskTreatmentApproval> findByApproverIdAndStatus(Long approverId, RiskTreatmentApproval.TreatmentApprovalStatus status);

    Optional<RiskTreatmentApproval> findByTreatmentDecisionId(Long treatmentDecisionId);
}

