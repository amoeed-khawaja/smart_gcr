package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.LinkType;
import com.smartgrc.backend.app.risk.entity.RiskLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UC-R2: Repository for risk links.
 */
@Repository
public interface RiskLinkRepository extends JpaRepository<RiskLink, Long> {

    List<RiskLink> findByRiskId(Long riskId);

    List<RiskLink> findByRiskIdAndLinkType(Long riskId, LinkType linkType);

    List<RiskLink> findByControlId(Long controlId);

    List<RiskLink> findByStandardId(Long standardId);

    void deleteByRiskId(Long riskId);
}

