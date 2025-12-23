package com.smartgrc.backend.app.policy.service;

import com.smartgrc.backend.app.policy.dto.PolicyCategoryDTO;

import java.util.List;

public interface PolicyCategoryService {

    PolicyCategoryDTO create(PolicyCategoryDTO dto);

    PolicyCategoryDTO update(Long id, PolicyCategoryDTO dto);

    void delete(Long id);

    PolicyCategoryDTO getById(Long id);

    List<PolicyCategoryDTO> getAll();
}
