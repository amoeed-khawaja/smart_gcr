package com.smartgrc.backend.app.risk.repository;

import com.smartgrc.backend.app.risk.entity.RiskReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiskReviewRepository extends JpaRepository<RiskReview, Long> {
    List<RiskReview> findByRisk_IdOrderByReviewDateDesc(Long riskId);
}
