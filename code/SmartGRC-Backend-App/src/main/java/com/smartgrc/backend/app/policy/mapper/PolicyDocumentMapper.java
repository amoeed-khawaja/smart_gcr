package com.smartgrc.backend.app.policy.mapper;

import com.smartgrc.backend.app.policy.dto.PolicyDocumentDTO;
import com.smartgrc.backend.app.policy.entity.PolicyDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface PolicyDocumentMapper {

    @Mapping(source = "policy.id", target = "policyId")
    PolicyDocumentDTO toDto(PolicyDocument entity);

    @Mapping(target = "policy", ignore = true)
    PolicyDocument toEntity(PolicyDocumentDTO dto);

    List<PolicyDocumentDTO> toDtoList(List<PolicyDocument> entities);
}
