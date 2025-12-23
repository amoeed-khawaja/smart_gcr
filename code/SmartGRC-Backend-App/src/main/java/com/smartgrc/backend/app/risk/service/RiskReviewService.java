package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskReviewRequest;
import com.smartgrc.backend.app.risk.dto.RiskReviewResponse;

import java.util.List;

public interface RiskReviewService {
    RiskReviewResponse createReview(Long riskId, RiskReviewRequest req);
    List<RiskReviewResponse> getReviewsForRisk(Long riskId);
}
