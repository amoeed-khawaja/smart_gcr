package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyDTO;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.entity.PolicyCategory;
import com.smartgrc.backend.app.policy.entity.PolicyVersion;
import com.smartgrc.backend.app.policy.mapper.PolicyMapper;
import com.smartgrc.backend.app.policy.repository.PolicyCategoryRepository;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import com.smartgrc.backend.app.policy.repository.PolicyVersionRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
// plus existing imports
import com.smartgrc.backend.app.policy.dto.PolicySearchCriteria;
import com.smartgrc.backend.app.policy.spec.PolicySpecification;
import com.smartgrc.backend.app.common.dto.PagedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.stream.Collectors;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.policy.dto.PolicyRiskSummary;
import java.time.Instant;

@Service
@Transactional
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;
    private final PolicyCategoryRepository categoryRepository;
    private final PolicyMapper mapper;
    private final PolicyVersionRepository policyVersionRepository;
    private final RiskRepository riskRepository;
    private final PolicyMapper policyMapper;


    public PolicyServiceImpl(PolicyRepository policyRepository,
                             PolicyCategoryRepository categoryRepository,
                             PolicyVersionRepository policyVersionRepository,
                             PolicyMapper mapper,
                             RiskRepository riskRepository, PolicyMapper policyMapper) {   // <-- add
        this.policyRepository = policyRepository;
        this.categoryRepository = categoryRepository;
        this.policyVersionRepository = policyVersionRepository;
        this.mapper = mapper;
        this.riskRepository = riskRepository;                    // <-- add
        this.policyMapper = policyMapper;
    }



    /*public PolicyServiceImpl(PolicyRepository policyRepository,
                             PolicyCategoryRepository categoryRepository,
                             PolicyMapper mapper, PolicyVersionRepository policyVersionRepository) {
        this.policyRepository = policyRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
        this.policyVersionRepository = policyVersionRepository;
    }*/

    @Override
    public PolicyDTO create(PolicyDTO dto) {
        Policy entity = mapper.toEntity(dto);

        PolicyCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("PolicyCategory not found: " + dto.getCategoryId()));
        entity.setCategory(category);

        // start with version 1
        entity.setCurrentVersionNumber(1);

        Policy saved = policyRepository.save(entity);

        // create initial version snapshot
        createVersionSnapshot(saved);

        return mapper.toDto(saved);
    }


    @Override
    public PolicyDTO update(Long id, PolicyDTO dto) {
        Policy existing = policyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + id));

        // update fields from DTO (except category which we handle separately)
        mapper.updateEntityFromDto(dto, existing);

        if (dto.getCategoryId() != null) {
            PolicyCategory category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("PolicyCategory not found: " + dto.getCategoryId()));
            existing.setCategory(category);
        }

        // increment version number
        Integer currentVersion = existing.getCurrentVersionNumber();
        if (currentVersion == null) {
            currentVersion = 0;
        }
        existing.setCurrentVersionNumber(currentVersion + 1);

        Policy saved = policyRepository.save(existing);

        // create new version snapshot
        createVersionSnapshot(saved);

        return mapper.toDto(saved);
    }

    @Override
    public void delete(Long id) {
        if (!policyRepository.existsById(id)) {
            throw new IllegalArgumentException("Policy not found: " + id);
        }
        policyRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyDTO getById(Long id) {
        Policy entity = policyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + id));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDTO> getAll() {
        return mapper.toDtoList(policyRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyDTO> getByCategory(Long categoryId) {
        List<Policy> policies = policyRepository.findByCategory_Id(categoryId);
        return mapper.toDtoList(policies);
    }

    private void createVersionSnapshot(Policy policy) {
        PolicyVersion version = new PolicyVersion();
        version.setPolicy(policy);
        version.setVersionNumber(policy.getCurrentVersionNumber());
        version.setCode(policy.getCode());
        version.setTitle(policy.getTitle());
        version.setDescription(policy.getDescription());
        version.setStatus(String.valueOf(policy.getStatus()));
        version.setEffectiveFrom(policy.getEffectiveFrom());
        version.setEffectiveTo(policy.getEffectiveTo());

        // If your Policy has some equivalent of "active", you can map it here later.
        // For now, we just mark historical versions as active=true by default.
        version.setActive(Boolean.TRUE);

        version.setCreatedAt(Instant.now());
        version.setUpdatedAt(Instant.now());

        policyVersionRepository.save(version);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PolicyDTO> search(PolicySearchCriteria criteria) {

        Sort sort = Sort.by("code").ascending();
        PageRequest pageable = PageRequest.of(0, 50, sort);

        Specification<Policy> spec = PolicySpecification.build(criteria);

        Page<Policy> page = policyRepository.findAll(spec, pageable);

        List<PolicyDTO> dtoList = page.getContent()
                .stream()
                .map(policyMapper::toDto)
                .collect(Collectors.toList());

        return PagedResponse.<PolicyDTO>builder()
                .content(dtoList)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .page(page.getNumber())
                .size(page.getSize())
                .last(page.isLast())   // 👈 this was the only missing bit
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyRiskSummary> getRisksForPolicy(Long policyId) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        return policy.getRisks().stream()
                .map(risk -> PolicyRiskSummary.builder()
                        .id(risk.getId())
                        .code(risk.getCode())
                        .title(risk.getTitle())
                        .category(
                                risk.getCategory() != null
                                        ? risk.getCategory().getTitle()   // 👈 convert entity → String
                                        : null
                        )
                        .status(risk.getStatus())
                        .inherentScore(risk.getInherentScore())
                        .residualScore(risk.getResidualScore())
                        .build())
                .toList();
    }


    @Override
    public void attachRisks(Long policyId, List<Long> riskIds) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        for (Long riskId : riskIds) {
            Risk risk = riskRepository.findById(riskId)
                    .orElseThrow(() -> new IllegalArgumentException("Risk not found: " + riskId));
            policy.getRisks().add(risk);
        }

        policyRepository.save(policy);
    }

    @Override
    public void detachRisk(Long policyId, Long riskId) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + policyId));

        policy.getRisks().removeIf(r -> r.getId().equals(riskId));

        policyRepository.save(policy);
    }


}
