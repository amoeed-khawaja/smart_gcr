package com.smartgrc.backend.app.policy.mapper;

import com.smartgrc.backend.app.policy.dto.PolicyVersionDTO;
import com.smartgrc.backend.app.policy.entity.PolicyVersion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PolicyVersionMapper {

    @Mapping(source = "policy.id", target = "policyId")
    PolicyVersionDTO toDto(PolicyVersion entity);

    @Mapping(target = "policy", ignore = true)
    PolicyVersion toEntity(PolicyVersionDTO dto);

    List<PolicyVersionDTO> toDtoList(List<PolicyVersion> entities);
}
