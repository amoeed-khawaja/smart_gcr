package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyCategoryDTO;
import com.smartgrc.backend.app.policy.mapper.PolicyCategoryMapper;
import com.smartgrc.backend.app.policy.entity.PolicyCategory;
import com.smartgrc.backend.app.policy.repository.PolicyCategoryRepository;
import com.smartgrc.backend.app.policy.service.PolicyCategoryService;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PolicyCategoryServiceImpl implements PolicyCategoryService {

    private final PolicyCategoryRepository repository;
    private final PolicyCategoryMapper mapper;
    private final PolicyRepository policyRepository;   // <-- ADD


    public PolicyCategoryServiceImpl(PolicyCategoryRepository repository,
                                     PolicyCategoryMapper mapper,
                                     PolicyRepository policyRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.policyRepository = policyRepository;   // <-- ADD
    }

    @Override
    public PolicyCategoryDTO create(PolicyCategoryDTO dto) {
        PolicyCategory entity = mapper.toEntity(dto);
        entity.setId(null); // ensure insert
        PolicyCategory saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    public PolicyCategoryDTO update(Long id, PolicyCategoryDTO dto) {
        PolicyCategory existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("PolicyCategory not found: " + id));

        mapper.updateEntityFromDto(dto, existing);
        PolicyCategory saved = repository.save(existing);
        return mapper.toDto(saved);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("PolicyCategory not found: " + id);
        }

        long count = policyRepository.countByCategory_Id(id);
        if (count > 0) {
            throw new IllegalStateException(
                    "Cannot delete Policy Category " + id +
                            " because it is referenced by " + count + " policy(ies)."
            );
        }

        repository.deleteById(id);
    }


    @Override
    @Transactional(readOnly = true)
    public PolicyCategoryDTO getById(Long id) {
        PolicyCategory entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("PolicyCategory not found: " + id));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyCategoryDTO> getAll() {
        return mapper.toDtoList(repository.findAll());
    }
}
