package com.smartgrc.backend.app.policy.mapper;

import com.smartgrc.backend.app.policy.dto.PolicyCategoryDTO;
import com.smartgrc.backend.app.policy.entity.PolicyCategory;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PolicyCategoryMapper {

    PolicyCategoryDTO toDto(PolicyCategory entity);

    PolicyCategory toEntity(PolicyCategoryDTO dto);

    void updateEntityFromDto(PolicyCategoryDTO dto, @MappingTarget PolicyCategory entity);

    List<PolicyCategoryDTO> toDtoList(List<PolicyCategory> entities);
}
