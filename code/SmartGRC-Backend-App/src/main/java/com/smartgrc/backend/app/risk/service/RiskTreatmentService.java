package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskTreatmentRequest;
import com.smartgrc.backend.app.risk.dto.RiskTreatmentResponse;

public interface RiskTreatmentService {

    RiskTreatmentResponse updateTreatment(Long riskId, RiskTreatmentRequest request);

    RiskTreatmentResponse getTreatment(Long riskId);
}
