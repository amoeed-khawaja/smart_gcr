package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.TreatmentPlanRequest;
import com.smartgrc.backend.app.risk.dto.TreatmentPlanResponse;

import java.util.List;

public interface RiskTreatmentPlanService {
    TreatmentPlanResponse create(Long riskId, TreatmentPlanRequest req);
    TreatmentPlanResponse update(Long planId, TreatmentPlanRequest req);
    void delete(Long planId);
    List<TreatmentPlanResponse> listByRisk(Long riskId);
}
