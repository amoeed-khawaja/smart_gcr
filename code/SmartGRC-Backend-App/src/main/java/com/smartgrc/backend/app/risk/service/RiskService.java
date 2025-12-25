package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.risk.dto.*;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentType;

import java.time.LocalDate;
import java.util.List;

public interface RiskService {

    RiskResponse create(RiskRequest request);

    RiskResponse update(Long id, RiskRequest request);

    RiskResponse updateAssessment(Long id, Integer likelihood, Integer impact);

    RiskResponse updateControls(Long id, java.util.List<Long> controlIds);

    RiskResponse updateTreatment(Long id, String plan, LocalDate dueDate,
                                 TreatmentStatus status);

    // UC-R1: Enhanced treatment selection
    RiskResponse selectTreatment(Long id, TreatmentType treatmentType, String plan, LocalDate dueDate, String justification);

    RiskResponse updateStatus(Long id, RiskStatus status);

    RiskResponse getById(Long id);

    PagedResponse<RiskResponse> search(RiskSearchRequest req, int page, int size);

    PagedResponse<RiskResponse> search(RiskSearchRequest request);

    // UC-R1: Mitigation management
    RiskMitigationResponse addMitigation(Long riskId, RiskMitigationRequest request);

    void removeMitigation(Long riskId, Long mitigationId);

    List<RiskMitigationResponse> getMitigations(Long riskId);
    
    // UC-R4: Search available implementations for mitigation
    List<AvailableImplementationResponse> searchAvailableImplementations(String query, Long controlId);

    // UC-R1: Update residual assessment (legacy - for backward compatibility)
    RiskResponse updateResidualAssessment(Long id, Integer likelihood, Integer impact);
    
    // UC-R5: Rate Residual Risk with full assessment recording
    RiskResponse recordResidualAssessment(Long id, ResidualAssessmentRequest request);

    // UC-R2: Risk Register Management
    RiskResponse closeRisk(Long id, String rationale);
    RiskResponse archiveRisk(Long id);
    RiskResponse unarchiveRisk(Long id);
    RiskLinkResponse addLink(Long riskId, RiskLinkRequest request);
    void removeLink(Long riskId, Long linkId);
    List<RiskLinkResponse> getLinks(Long riskId);
}
