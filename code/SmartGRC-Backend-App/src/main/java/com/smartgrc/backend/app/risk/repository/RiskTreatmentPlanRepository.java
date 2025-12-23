package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskTreatmentPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiskTreatmentPlanRepository extends JpaRepository<RiskTreatmentPlan, Long> {
    List<RiskTreatmentPlan> findByRiskIdOrderByDueDateAsc(Long riskId);
}
