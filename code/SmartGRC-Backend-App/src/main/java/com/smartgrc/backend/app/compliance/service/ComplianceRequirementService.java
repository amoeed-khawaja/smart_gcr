package com.smartgrc.backend.app.compliance.service;

import com.smartgrc.backend.app.compliance.dto.ComplianceRequirementRequest;
import com.smartgrc.backend.app.compliance.dto.ComplianceRequirementResponse;

import java.util.List;

public interface ComplianceRequirementService {

    ComplianceRequirementResponse create(ComplianceRequirementRequest request, Long currentUserId);

    ComplianceRequirementResponse update(Long id, ComplianceRequirementRequest request, Long currentUserId);

    ComplianceRequirementResponse getById(Long id);

    List<ComplianceRequirementResponse> getAll();

    void delete(Long id);

    void deleteById(Long id);

    // NEW — link/unlink mappings
    ComplianceRequirementResponse linkPolicies(Long id, List<Long> policyIds);

    ComplianceRequirementResponse unlinkPolicy(Long id, Long policyId);

    ComplianceRequirementResponse linkControls(Long id, List<Long> controlIds);

    ComplianceRequirementResponse unlinkControl(Long id, Long controlId);
}
