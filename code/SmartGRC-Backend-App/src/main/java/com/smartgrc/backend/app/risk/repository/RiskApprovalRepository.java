package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskApproval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiskApprovalRepository extends JpaRepository<RiskApproval, Long> {

    List<RiskApproval> findByRiskId(Long riskId);
}
