package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.AssessmentType;
import com.smartgrc.backend.app.risk.entity.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-R3: Repository for risk assessments.
 */
@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {

    List<RiskAssessment> findByRiskIdOrderByAssessedAtDesc(Long riskId);

    List<RiskAssessment> findByRiskIdAndAssessmentTypeOrderByAssessedAtDesc(Long riskId, AssessmentType type);

    RiskAssessment findFirstByRiskIdAndAssessmentTypeOrderByAssessedAtDesc(Long riskId, AssessmentType type);
}

