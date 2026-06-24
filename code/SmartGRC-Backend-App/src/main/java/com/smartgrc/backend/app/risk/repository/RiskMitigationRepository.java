package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskMitigation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-R1: Repository for risk mitigations.
 */
@Repository
public interface RiskMitigationRepository extends JpaRepository<RiskMitigation, Long> {

    List<RiskMitigation> findByRiskId(Long riskId);

    List<RiskMitigation> findByControlId(Long controlId);

    List<RiskMitigation> findByImplementationId(Long implementationId);

    void deleteByRiskId(Long riskId);
}

