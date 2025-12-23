package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.risk.dto.*;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;

import java.time.LocalDate;

public interface RiskService {

    RiskResponse create(RiskRequest request);

    RiskResponse update(Long id, RiskRequest request);

    RiskResponse updateAssessment(Long id, Integer likelihood, Integer impact);

    RiskResponse updateControls(Long id, java.util.List<Long> controlIds);

    RiskResponse updateTreatment(Long id, String plan, LocalDate dueDate,
                                 TreatmentStatus status);

    RiskResponse updateStatus(Long id, RiskStatus status);

    RiskResponse getById(Long id);

    PagedResponse<RiskResponse> search(RiskSearchRequest req, int page, int size);

    PagedResponse<RiskResponse> search(RiskSearchRequest request);
}
