package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyVersionDTO;
import com.smartgrc.backend.app.policy.entity.PolicyVersion;
import com.smartgrc.backend.app.policy.mapper.PolicyVersionMapper;
import com.smartgrc.backend.app.policy.repository.PolicyVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PolicyVersionServiceImpl implements PolicyVersionService {

    private final PolicyVersionRepository repository;
    private final PolicyVersionMapper mapper;

    public PolicyVersionServiceImpl(PolicyVersionRepository repository,
                                    PolicyVersionMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyVersionDTO> getVersionsForPolicy(Long policyId) {
        List<PolicyVersion> versions =
                repository.findByPolicy_IdOrderByVersionNumberDesc(policyId);
        return mapper.toDtoList(versions);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyVersionDTO getVersion(Long policyId, Integer versionNumber) {
        PolicyVersion version = repository
                .findByPolicy_IdAndVersionNumber(policyId, versionNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Policy version not found for policyId=" + policyId +
                                ", version=" + versionNumber
                ));
        return mapper.toDto(version);
    }
}
