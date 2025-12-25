package com.smartgrc.backend.app.standard.service;

import com.smartgrc.backend.app.standard.dto.StandardRequest;
import com.smartgrc.backend.app.standard.dto.StandardRequirementRequest;
import com.smartgrc.backend.app.standard.dto.StandardResponse;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import com.smartgrc.backend.app.standard.entity.StandardType;
import com.smartgrc.backend.app.standard.repository.StandardRepository;
import com.smartgrc.backend.app.standard.repository.StandardRequirementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StandardServiceImpl implements StandardService {

    private final StandardRepository standardRepository;
    private final StandardRequirementRepository standardRequirementRepository;

    // --------------------------------------------------
    // Standards
    // --------------------------------------------------

    @Override
    public StandardResponse createStandard(StandardRequest request) {

        // Optional: avoid duplicate name+version
        if (standardRepository.existsByNameIgnoreCaseAndVersionIgnoreCase(
                request.getName(), request.getVersion())) {
            throw new IllegalArgumentException(
                    "Standard with same name and version already exists: "
                            + request.getName() + " v" + request.getVersion()
            );
        }

        StandardType typeEnum = null;
        if (request.getType() != null) {
            // Expecting "EXTERNAL"/"INTERNAL" etc.
            typeEnum = StandardType.valueOf(request.getType());
        }

        Standard standard = Standard.builder()
                .name(request.getName())
                .type(typeEnum)                    // entity field = StandardType
                .version(request.getVersion())
                .source(request.getSource())
                .description(request.getDescription())
                .active(true)                      // default active on create
                .build();

        Standard saved = standardRepository.save(standard);
        return toResponse(saved);
    }

    @Override
    public StandardResponse updateStandard(Long id, StandardRequest request) {
        Standard standard = standardRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Standard not found with id: " + id));

        if (request.getName() != null) {
            standard.setName(request.getName());
        }

        if (request.getType() != null) {
            // Convert String -> Enum
            standard.setType(StandardType.valueOf(request.getType()));
        }

        if (request.getVersion() != null) {
            standard.setVersion(request.getVersion());
        }

        if (request.getSource() != null) {
            standard.setSource(request.getSource());
        }

        if (request.getDescription() != null) {
            standard.setDescription(request.getDescription());
        }

        // Handle active status (for activate/deactivate workflow)
        if (request.isActive() != standard.isActive()) {
            standard.setActive(request.isActive());
        }

        Standard saved = standardRepository.save(standard);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StandardResponse getStandard(Long id) {
        Standard standard = standardRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Standard not found with id: " + id));

        return toResponse(standard);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StandardResponse> getAllStandards(boolean onlyActive) {
        List<Standard> standards = onlyActive
                ? standardRepository.findByActiveTrue()
                : standardRepository.findAll();

        return standards.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Optional helper method (NOT in interface, so no @Override)
    @Transactional(readOnly = true)
    public List<StandardResponse> getAllStandards() {
        return getAllStandards(false);
    }

    @Override
    public void deactivateStandard(Long standardId) {
        Standard standard = standardRepository.findById(standardId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Standard not found with id: " + standardId));

        standard.setActive(false);
        standardRepository.save(standard);
    }

    // --------------------------------------------------
    // Requirements
    // --------------------------------------------------

    @Override
    public StandardResponse addRequirement(Long standardId, StandardRequirementRequest request) {
        Standard standard = standardRepository.findById(standardId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Standard not found with id: " + standardId));

        // Business Rule: Unique requirement codes per standard (UC-P2)
        if (request.getCode() != null && !request.getCode().isBlank()) {
            if (standardRequirementRepository.existsByStandardIdAndCodeIgnoreCase(standardId, request.getCode())) {
                throw new IllegalArgumentException(
                        "Requirement with code '" + request.getCode() + "' already exists in this standard. " +
                        "Requirement codes must be unique within a standard."
                );
            }
        }

        StandardRequirement requirement = StandardRequirement.builder()
                .code(request.getCode())
                .title(request.getTitle())
                .category(request.getCategory())        // assuming field exists in entity
                .description(request.getDescription())
                .standard(standard)
                .build();

        standardRequirementRepository.save(requirement);

        // keep bidirectional collection in sync if initialized
        if (standard.getRequirements() != null) {
            standard.getRequirements().add(requirement);
        }

        return toResponse(standard);
    }


    @Override
    public StandardResponse updateRequirement(Long standardId,
                                              Long requirementId,
                                              StandardRequirementRequest request) {

        StandardRequirement requirement = standardRequirementRepository.findById(requirementId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Requirement not found with id: " + requirementId));

        if (!requirement.getStandard().getId().equals(standardId)) {
            throw new IllegalArgumentException("Requirement does not belong to the given standard");
        }

        // Business Rule: Unique requirement codes per standard (UC-P2)
        if (request.getCode() != null && !request.getCode().isBlank() && !request.getCode().equals(requirement.getCode())) {
            if (standardRequirementRepository.existsByStandardIdAndCodeIgnoreCase(standardId, request.getCode())) {
                throw new IllegalArgumentException(
                        "Requirement with code '" + request.getCode() + "' already exists in this standard. " +
                        "Requirement codes must be unique within a standard."
                );
            }
        }

        if (request.getCode() != null) {
            requirement.setCode(request.getCode());
        }
        if (request.getTitle() != null) {
            requirement.setTitle(request.getTitle());
        }
        if (request.getCategory() != null) {
            requirement.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            requirement.setDescription(request.getDescription());
        }

        standardRequirementRepository.save(requirement);
        return toResponse(requirement.getStandard());
    }

    @Override
    public StandardResponse removeRequirement(Long standardId, Long requirementId) {
        StandardRequirement requirement = standardRequirementRepository.findById(requirementId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Requirement not found with id: " + requirementId));

        Standard standard = requirement.getStandard();
        if (!standard.getId().equals(standardId)) {
            throw new IllegalArgumentException("Requirement does not belong to the given standard");
        }

        // Remove from collection if loaded
        if (standard.getRequirements() != null) {
            standard.getRequirements().removeIf(r -> requirementId.equals(r.getId()));
        }

        standardRequirementRepository.delete(requirement);

        return toResponse(standard);
    }

    // --------------------------------------------------
    // Extra helper for summaries (NOT in interface)
    // --------------------------------------------------

    @Transactional(readOnly = true)
    @Override
    public List<StandardResponse.StandardSummary> getStandardSummaries() {

        return standardRepository.findAll()
                .stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // Mapping helpers
    // --------------------------------------------------

    private StandardResponse toResponse(Standard standard) {
        return StandardResponse.builder()
                .id(standard.getId())
                .name(standard.getName())
                .type(standard.getType() != null ? standard.getType().name() : null) // Enum -> String
                .version(standard.getVersion())
                .source(standard.getSource())
                .description(standard.getDescription())
                .active(standard.isActive())
                .requirements(
                        standard.getRequirements() == null
                                ? Collections.emptyList()
                                : standard.getRequirements()
                                .stream()
                                .map(this::toRequirementSummary)
                                .collect(Collectors.toList())
                )
                .build();
    }

    private StandardResponse.StandardSummary toSummary(Standard standard) {
        return StandardResponse.StandardSummary.builder()
                .id(standard.getId())
                .name(standard.getName())
                .type(standard.getType() != null ? standard.getType().name() : null)
                .version(standard.getVersion())
                .active(standard.isActive())
                .build();
    }

    private StandardResponse.RequirementSummary toRequirementSummary(StandardRequirement req) {
        return StandardResponse.RequirementSummary.builder()
                .id(req.getId())
                .code(req.getCode())
                .title(req.getTitle())
                .category(req.getCategory())
                .build();
    }
}
