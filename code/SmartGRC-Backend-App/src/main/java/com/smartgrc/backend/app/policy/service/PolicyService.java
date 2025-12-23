package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyDTO;

import java.util.List;
import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import com.smartgrc.backend.app.policy.dto.PolicySearchCriteria;
import org.springframework.transaction.annotation.Transactional;
import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.policy.dto.PolicyDTO;


public interface PolicyService {

    PolicyDTO create(PolicyDTO dto);

    PolicyDTO update(Long id, PolicyDTO dto);

    void delete(Long id);

    PolicyDTO getById(Long id);

    List<PolicyDTO> getAll();

    List<PolicyDTO> getByCategory(Long categoryId);

    @Transactional(readOnly = true)
    PagedResponse<PolicyDTO> search(PolicySearchCriteria criteria);

    List<PolicyRiskSummary> getRisksForPolicy(Long policyId);

    void attachRisks(Long policyId, List<Long> riskIds);

    void detachRisk(Long policyId, Long riskId);
}
