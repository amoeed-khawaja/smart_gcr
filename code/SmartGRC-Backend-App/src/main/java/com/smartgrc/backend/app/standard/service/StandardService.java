package com.smartgrc.backend.app.standard.service;

import com.smartgrc.backend.app.standard.dto.StandardRequest;
import com.smartgrc.backend.app.standard.dto.StandardResponse;
import com.smartgrc.backend.app.standard.dto.StandardRequirementRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface StandardService {

    StandardResponse createStandard(StandardRequest request);

    StandardResponse updateStandard(Long id, StandardRequest request);

    StandardResponse getStandard(Long id);

    List<StandardResponse> getAllStandards(boolean onlyActive);

    @Transactional(readOnly = true)
    List<StandardResponse> getAllStandards();

    void deactivateStandard(Long id);

    StandardResponse addRequirement(Long standardId, StandardRequirementRequest request);

    StandardResponse updateRequirement(Long standardId, Long requirementId, StandardRequirementRequest request);

    StandardResponse removeRequirement(Long standardId, Long requirementId);

    @Transactional(readOnly = true)
    List<StandardResponse.StandardSummary> getStandardSummaries();
}
