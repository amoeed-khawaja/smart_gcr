package com.smartgrc.backend.app.compliance.service;

import com.smartgrc.backend.app.compliance.dto.ControlRequirementDto;
import com.smartgrc.backend.app.compliance.dto.CreateControlRequirementRequest;
import com.smartgrc.backend.app.compliance.entity.ControlFramework;
import com.smartgrc.backend.app.compliance.entity.ControlRequirement;
import com.smartgrc.backend.app.control.repository.ControlFrameworkRepository;
import com.smartgrc.backend.app.compliance.repository.ControlRequirementRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ControlRequirementService {

    private final ControlRequirementRepository requirementRepository;
    private final ControlFrameworkRepository frameworkRepository;

    public ControlRequirementService(ControlRequirementRepository requirementRepository,
                                     ControlFrameworkRepository frameworkRepository) {
        this.requirementRepository = requirementRepository;
        this.frameworkRepository = frameworkRepository;
    }

    public List<ControlRequirementDto> getAll() {
        return requirementRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ControlRequirementDto create(CreateControlRequirementRequest req) {
        ControlFramework framework = frameworkRepository.findById(req.getFrameworkId())
                .orElseThrow(() -> new RuntimeException("Framework not found: " + req.getFrameworkId()));

        ControlRequirement entity = new ControlRequirement(
                req.getReference(),
                req.getTitle(),
                req.getDescription(),
                framework
        );
        return toDto(requirementRepository.save(entity));
    }

    private ControlRequirementDto toDto(ControlRequirement r) {
        ControlFramework f = r.getFramework();
        return new ControlRequirementDto(
                r.getId(),
                r.getReference(),
                r.getTitle(),
                r.getDescription(),
                f != null ? f.getId() : null,
                f != null ? f.getCode() : null,
                f != null ? f.getName() : null
        );
    }
}
