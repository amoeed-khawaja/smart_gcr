package com.smartgrc.backend.app.control.service;

import com.smartgrc.backend.app.control.dto.*;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.entity.ControlImplementation;
import com.smartgrc.backend.app.control.entity.ControlStandardMapping;
import com.smartgrc.backend.app.control.entity.ControlEnums;
import com.smartgrc.backend.app.control.repository.ControlImplementationRepository;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.control.repository.ControlStandardMappingRepository;
import com.smartgrc.backend.app.program.entity.Program;
import com.smartgrc.backend.app.program.repository.ProgramRepository;
import com.smartgrc.backend.app.standard.entity.Standard;
import com.smartgrc.backend.app.standard.entity.StandardRequirement;
import com.smartgrc.backend.app.standard.repository.StandardRequirementRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ControlServiceImpl implements ControlService {

    private final ControlRepository controlRepository;
    private final ControlStandardMappingRepository mappingRepository;
    private final ControlImplementationRepository implementationRepository;
    private final ProgramRepository programRepository;
    private final StandardRequirementRepository standardRequirementRepository;
    private final UserRepository userRepository;

    // --------------------------------------------------------------------
    // CREATE CONTROL
    // --------------------------------------------------------------------
    @Override
    public ControlResponse createControl(ControlRequest request) {

        if (controlRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new IllegalArgumentException("Control with this code already exists");
        }

        Control control = new Control();

        control.setCode(request.getCode());
        control.setName(request.getName());
        control.setDescription(request.getDescription());

        // FIX: unified enum usage
        control.setType(request.getType());
        control.setCategory(request.getCategory());
        control.setEnforcement(request.getEnforcement());

        control.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : ControlEnums.ControlStatus.DRAFT
        );

        control.setFrequency(request.getFrequency());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Owner user not found: " + request.getOwnerId()));
            control.setOwner(owner);
        }

        control.computeEffectiveness();

        Control saved = controlRepository.save(control);
        return toResponse(saved);
    }

    // --------------------------------------------------------------------
    // UPDATE CONTROL
    // --------------------------------------------------------------------
    @Override
    public ControlResponse updateControl(Long id, ControlRequest request) {
        Control control = controlRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Control not found: " + id));

        if (request.getCode() != null) control.setCode(request.getCode());
        if (request.getName() != null) control.setName(request.getName());

        control.setDescription(request.getDescription());

        if (request.getType() != null) control.setType(request.getType());
        if (request.getCategory() != null) control.setCategory(request.getCategory());
        if (request.getEnforcement() != null) control.setEnforcement(request.getEnforcement());
        if (request.getStatus() != null) control.setStatus(request.getStatus());
        if (request.getFrequency() != null) control.setFrequency(request.getFrequency());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Owner user not found: " + request.getOwnerId()));
            control.setOwner(owner);
        }

        Control saved = controlRepository.save(control);
        return toResponse(saved);
    }

    // --------------------------------------------------------------------
    // GET BY ID
    // --------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public ControlResponse getControl(Long id) {
        Control control = controlRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Control not found: " + id));
        return toResponse(control);
    }

    // --------------------------------------------------------------------
    // LIST ALL
    // --------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ControlResponse> getAllControls() {
        return controlRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // --------------------------------------------------------------------
    // DELETE
    // --------------------------------------------------------------------
    @Override
    public void deleteControl(Long id) {
        if (!controlRepository.existsById(id)) {
            throw new EntityNotFoundException("Control not found: " + id);
        }
        controlRepository.deleteById(id);
    }

    // --------------------------------------------------------------------
    // ADD MAPPINGS
    // --------------------------------------------------------------------
    @Override
    public ControlResponse addMappings(Long controlId, ControlMappingRequest request) {

        Control control = controlRepository.findById(controlId)
                .orElseThrow(() -> new EntityNotFoundException("Control not found: " + controlId));

        // Business Rule: Deprecated controls cannot be newly mapped (UC-C1)
        if (control.getStatus() == ControlEnums.ControlStatus.DEPRECATED) {
            throw new IllegalArgumentException(
                    "Cannot create new mappings for deprecated controls. " +
                    "Deprecated controls preserve existing mappings but cannot accept new ones."
            );
        }

        Program program = null;

        if (request.getProgramId() != null) {
            program = programRepository.findById(request.getProgramId())
                    .orElseThrow(() -> new EntityNotFoundException("Program not found: " + request.getProgramId()));
        }

        for (Long reqId : request.getStandardRequirementIds()) {

            StandardRequirement req = standardRequirementRepository.findById(reqId)
                    .orElseThrow(() -> new EntityNotFoundException("StandardRequirement not found: " + reqId));

            Long programId = (program != null ? program.getId() : null);

            // Business Rule: Prevent duplicate mappings (UC-C1)
            if (programId != null &&
                    mappingRepository.existsByControlIdAndStandardRequirementIdAndProgramId(
                            controlId, req.getId(), programId)) {
                throw new IllegalArgumentException(
                        String.format("A mapping already exists for control '%s' to requirement '%s' in program '%s'.",
                                control.getCode() != null ? control.getCode() : control.getName(),
                                req.getCode(),
                                program.getName())
                );
            }

            ControlStandardMapping mapping = ControlStandardMapping.builder()
                    .control(control)
                    .standardRequirement(req)
                    .program(program)
                    .build();

            mappingRepository.save(mapping);
        }

        // reload control with fresh mappings
        control = controlRepository.findById(controlId)
                .orElseThrow(() -> new EntityNotFoundException("Control not found after update: " + controlId));

        return toResponse(control);
    }

    // --------------------------------------------------------------------
    // REMOVE MAPPING
    // --------------------------------------------------------------------
    @Override
    public ControlResponse removeMapping(Long controlId, Long mappingId) {

        Control control = controlRepository.findById(controlId)
                .orElseThrow(() -> new EntityNotFoundException("Control not found: " + controlId));

        control.getMappings().removeIf(m -> m.getId().equals(mappingId));

        controlRepository.save(control);
        return toResponse(control);
    }

    // --------------------------------------------------------------------
    // IMPLEMENTATIONS LIST
    // --------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ControlImplementationResponse> getImplementations(Long controlId) {
        return implementationRepository.findByControlId(controlId)
                .stream()
                .map(this::toImplementationResponse)
                .collect(Collectors.toList());
    }

    // --------------------------------------------------------------------
    // LIFECYCLE MANAGEMENT (UC-C1)
    // --------------------------------------------------------------------
    @Override
    @Transactional
    public ControlResponse updateStatus(Long id, String status) {
        Control control = controlRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Control not found: " + id));

        try {
            ControlEnums.ControlStatus newStatus = ControlEnums.ControlStatus.valueOf(status.toUpperCase());
            
            // Validate status transition
            ControlEnums.ControlStatus currentStatus = control.getStatus();
            if (currentStatus == ControlEnums.ControlStatus.DEPRECATED && 
                newStatus != ControlEnums.ControlStatus.DEPRECATED) {
                throw new IllegalArgumentException(
                        "Cannot change status from DEPRECATED. Deprecated controls preserve history and cannot be reactivated."
                );
            }

            control.setStatus(newStatus);
            control.computeEffectiveness(); // Recalculate effectiveness based on new status
            
            Control saved = controlRepository.save(control);
            return toResponse(saved);
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Cannot change status")) {
                throw e;
            }
            throw new IllegalArgumentException("Invalid status: " + status + ". Valid values: DRAFT, ACTIVE, DEPRECATED");
        }
    }

    // --------------------------------------------------------------------
    // DTO MAPPING
    // --------------------------------------------------------------------
    private ControlResponse toResponse(Control control) {

        return ControlResponse.builder()
                .id(control.getId())
                .code(control.getCode())
                .name(control.getName())
                .description(control.getDescription())
                .type(control.getType())
                .category(control.getCategory())
                .enforcement(control.getEnforcement())
                .status(control.getStatus())
                .frequency(control.getFrequency())
                .workflowStatus(control.getWorkflowStatus()) // UC-C4
                .ownerId(control.getOwner() != null ? control.getOwner().getId() : null)
                .ownerName(control.getOwner() != null ? control.getOwner().getUsername() : null)
                .createdAt(control.getCreatedAt())
                .updatedAt(control.getUpdatedAt())
                .mappings(
                        control.getMappings().stream()
                                .map(m -> {
                                    StandardRequirement req = m.getStandardRequirement();
                                    Standard std = req.getStandard();
                                    return ControlResponse.ControlMappingSummary.builder()
                                            .id(m.getId())
                                            .programId(m.getProgram() != null ? m.getProgram().getId() : null)
                                            .programName(m.getProgram() != null ? m.getProgram().getName() : null)
                                            .standardRequirementId(req.getId())
                                            .standardName(std != null ? std.getName() : null)
                                            .requirementCode(req.getCode())
                                            .requirementTitle(req.getTitle())
                                            .build();
                                })
                                .collect(Collectors.toList())
                )
                .implementations(
                        control.getImplementations().stream()
                                .map(impl -> ControlResponse.ControlImplementationSummary.builder()
                                        .id(impl.getId())
                                        .name(impl.getName())
                                        .status(impl.getStatus() != null ? impl.getStatus().name() : null)
                                        .ownerName(impl.getOwner() != null ? impl.getOwner().getUsername() : null)
                                        .build())
                                .collect(Collectors.toList())
                )
                .build();
    }

    private ControlImplementationResponse toImplementationResponse(ControlImplementation impl) {

        return ControlImplementationResponse.builder()
                .id(impl.getId())
                .controlId(impl.getControl().getId())
                .controlCode(impl.getControl().getCode())
                .name(impl.getName())
                .description(impl.getDescription())
                .relatedAssets(impl.getRelatedAssets())
                .ownerId(impl.getOwner() != null ? impl.getOwner().getId() : null)
                .ownerName(impl.getOwner() != null ? impl.getOwner().getUsername() : null)
                .status(impl.getStatus())
                .evidenceLinks(impl.getEvidenceLinks())
                .createdAt(impl.getCreatedAt())
                .updatedAt(impl.getUpdatedAt())
                .build();
    }
}
