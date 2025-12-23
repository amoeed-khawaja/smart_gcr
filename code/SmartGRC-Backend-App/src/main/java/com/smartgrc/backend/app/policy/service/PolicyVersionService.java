package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyVersionDTO;

import java.util.List;

public interface PolicyVersionService {

    List<PolicyVersionDTO> getVersionsForPolicy(Long policyId);

    PolicyVersionDTO getVersion(Long policyId, Integer versionNumber);
}
