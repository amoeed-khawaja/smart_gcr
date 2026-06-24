package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskTreatmentDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UC-R6: Repository for risk treatment decisions.
 */
@Repository
public interface RiskTreatmentDecisionRepository extends JpaRepository<RiskTreatmentDecision, Long> {

    List<RiskTreatmentDecision> findByRiskId(Long riskId);

    Optional<RiskTreatmentDecision> findByRiskIdAndApprovalStatus(Long riskId, RiskTreatmentDecision.TreatmentDecisionApprovalStatus status);

    List<RiskTreatmentDecision> findByRiskIdOrderByCreatedAtDesc(Long riskId);
}

