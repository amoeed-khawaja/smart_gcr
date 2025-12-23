package com.smartgrc.backend.app.policy.mapper;

import com.smartgrc.backend.app.policy.dto.PolicyDTO;
import com.smartgrc.backend.app.policy.entity.Policy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PolicyMapper {

    // Entity -> DTO
    @Mapping(source = "category.id",   target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    PolicyDTO toDto(Policy entity);

    // DTO -> Entity
    @Mapping(target = "category", ignore = true)  // we will set category in service
    Policy toEntity(PolicyDTO dto);

    // DTO -> existing Entity (update)
    @Mapping(target = "category", ignore = true)
    void updateEntityFromDto(PolicyDTO dto, @MappingTarget Policy entity);

    List<PolicyDTO> toDtoList(List<Policy> entities);
}
