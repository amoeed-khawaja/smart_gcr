package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.ProjectLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-R6: Repository for project links to risks.
 */
@Repository
public interface RiskProjectLinkRepository extends JpaRepository<ProjectLink, Long> {

    List<ProjectLink> findByRiskId(Long riskId);

    List<ProjectLink> findByTreatmentDecisionId(Long treatmentDecisionId);

    void deleteByRiskId(Long riskId);
}

