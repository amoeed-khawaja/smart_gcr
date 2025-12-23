package com.smartgrc.backend.app.compliance.service;

import com.smartgrc.backend.app.compliance.dto.ComplianceRequirementRequest;
import com.smartgrc.backend.app.compliance.dto.ComplianceRequirementResponse;
import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.compliance.repository.ComplianceRequirementRepository;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ComplianceRequirementServiceImpl implements ComplianceRequirementService {

    private final ComplianceRequirementRepository repository;
    private final PolicyRepository policyRepository;
    private final ControlRepository controlRepository;

    @Override
    public ComplianceRequirementResponse create(ComplianceRequirementRequest request, Long currentUserId) {
        ComplianceRequirement entity = new ComplianceRequirement();
        mapToEntity(request, entity);
        entity.setCreatedBy(currentUserId);

        entity.computeReadinessScore();

        return mapToResponse(repository.save(entity));
    }

    @Override
    public ComplianceRequirementResponse update(Long id, ComplianceRequirementRequest request, Long currentUserId) {
        ComplianceRequirement entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Compliance Requirement not found: " + id));

        mapToEntity(request, entity);
        entity.setUpdatedBy(currentUserId);

        entity.computeReadinessScore();

        return mapToResponse(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public ComplianceRequirementResponse getById(Long id) {
        ComplianceRequirement entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Compliance Requirement not found: " + id));
        return mapToResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplianceRequirementResponse> getAll() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Compliance Requirement not found: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Compliance Requirement not found: " + id);
        }
        repository.deleteById(id);
    }

    // ------------------------------------------------------
    // NEW: LINK / UNLINK POLICIES
    // ------------------------------------------------------
    @Override
    public ComplianceRequirementResponse linkPolicies(Long id, List<Long> policyIds) {
        ComplianceRequirement req = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Requirement not found: " + id));

        policyIds.forEach(pid -> {
            Policy p = policyRepository.findById(pid)
                    .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + pid));
            req.getPolicies().add(p);
        });

        req.computeReadinessScore();
        return mapToResponse(repository.save(req));
    }

    @Override
    public ComplianceRequirementResponse unlinkPolicy(Long id, Long policyId) {
        ComplianceRequirement req = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Requirement not found: " + id));

        req.getPolicies().removeIf(p -> p.getId().equals(policyId));

        req.computeReadinessScore();
        return mapToResponse(repository.save(req));
    }

    // ------------------------------------------------------
    // NEW: LINK / UNLINK CONTROLS
    // ------------------------------------------------------
    @Override
    public ComplianceRequirementResponse linkControls(Long id, List<Long> controlIds) {
        ComplianceRequirement req = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Requirement not found: " + id));

        controlIds.forEach(cid -> {
            Control c = controlRepository.findById(cid)
                    .orElseThrow(() -> new EntityNotFoundException("Control not found: " + cid));
            req.getControls().add(c);
        });

        req.computeReadinessScore();
        return mapToResponse(repository.save(req));
    }

    @Override
    public ComplianceRequirementResponse unlinkControl(Long id, Long controlId) {
        ComplianceRequirement req = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Requirement not found: " + id));

        req.getControls().removeIf(c -> c.getId().equals(controlId));

        req.computeReadinessScore();
        return mapToResponse(repository.save(req));
    }

    // ------------------------------------------------------
    // HELPERS
    // ------------------------------------------------------
    private void mapToEntity(ComplianceRequirementRequest request, ComplianceRequirement entity) {
        entity.setFramework(request.getFramework());
        entity.setClauseCode(request.getClauseCode());
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setRegion(request.getRegion());

        if (request.getDomain() != null) {
            entity.setDomain(request.getDomain());
        }

        if (request.getMandatory() != null) {
            entity.setMandatory(request.getMandatory());
        }
    }


    private ComplianceRequirementResponse mapToResponse(ComplianceRequirement entity) {
        ComplianceRequirementResponse dto = new ComplianceRequirementResponse();
        dto.setId(entity.getId());
        dto.setFramework(entity.getFramework());
        dto.setClauseCode(entity.getClauseCode());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setRegion(entity.getRegion());

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        dto.setPolicyIds(
                entity.getPolicies().stream()
                        .map(Policy::getId)
                        .collect(Collectors.toSet())
        );

        dto.setControlIds(
                entity.getControls().stream()
                        .map(Control::getId)
                        .collect(Collectors.toSet())
        );

        // NEW fields
        dto.setDomain(entity.getDomain());
        dto.setMandatory(entity.getMandatory());
        dto.setReadinessScore(entity.getReadinessScore());

        return dto;
    }
}