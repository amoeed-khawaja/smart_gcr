package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskAssessmentResponse;
import com.smartgrc.backend.app.risk.dto.RiskMatrixConfigResponse;
import com.smartgrc.backend.app.risk.entity.AssessmentType;

import java.util.List;

/**
 * UC-R3: Service for managing risk assessments and matrix configuration.
 */
public interface RiskAssessmentService {

    RiskAssessmentResponse recordInherentAssessment(Long riskId, Integer likelihood, Integer impact, String notes, Long assessedById);
    
    // UC-R5: Record residual assessment
    RiskAssessmentResponse recordResidualAssessment(Long riskId, Integer likelihood, Integer impact, String notes, Long assessedById);

    List<RiskAssessmentResponse> getAssessmentHistory(Long riskId, AssessmentType type);

    List<RiskAssessmentResponse> getAllAssessmentHistory(Long riskId);

    RiskMatrixConfigResponse getActiveMatrixConfig();

    RiskMatrixConfigResponse createMatrixConfig(RiskMatrixConfigResponse config);

    RiskMatrixConfigResponse updateMatrixConfig(Long id, RiskMatrixConfigResponse config);

    void setActiveMatrixConfig(Long id);
}

