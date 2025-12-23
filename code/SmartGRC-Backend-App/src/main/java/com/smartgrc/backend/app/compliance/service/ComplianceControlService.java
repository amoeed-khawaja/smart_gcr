package com.smartgrc.backend.app.compliance.service;

import com.smartgrc.backend.app.compliance.dto.ControlDto;
import com.smartgrc.backend.app.compliance.dto.CreateControlRequest;
import com.smartgrc.backend.app.compliance.dto.UpdateControlRequest;
import com.smartgrc.backend.app.compliance.entity.Control;
import com.smartgrc.backend.app.compliance.entity.ControlRequirement;
import com.smartgrc.backend.app.compliance.repository.ComplianceControlRepository;
import com.smartgrc.backend.app.compliance.repository.ControlRequirementRepository;
import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.risk.repository.RiskRepository;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComplianceControlService {

    private final ComplianceControlRepository controlRepository;
    private final ControlRequirementRepository requirementRepository;
    private final UserRepository userRepository;
    private final PolicyRepository policyRepository;
    private final RiskRepository riskRepository;

    public ComplianceControlService(ComplianceControlRepository controlRepository,
                                    ControlRequirementRepository requirementRepository,
                                    UserRepository userRepository,
                                    PolicyRepository policyRepository,
                                    RiskRepository riskRepository) {
        this.controlRepository = controlRepository;
        this.requirementRepository = requirementRepository;
        this.userRepository = userRepository;
        this.policyRepository = policyRepository;
        this.riskRepository = riskRepository;
    }

    public List<ControlDto> getAll() {
        return controlRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ControlDto getById(Long id) {
        Control c = controlRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Control not found: " + id));
        return toDto(c);
    }

    @Transactional
    public ControlDto create(CreateControlRequest req) {
        ControlRequirement requirement = null;
        if (req.getRequirementId() != null) {
            requirement = requirementRepository.findById(req.getRequirementId())
                    .orElseThrow(() -> new RuntimeException("Requirement not found: " + req.getRequirementId()));
        }

        User owner = userRepository.findByUsername(req.getOwnerUsername())
                .orElseThrow(() -> new RuntimeException("Owner not found: " + req.getOwnerUsername()));

        Policy policy = null;
        if (req.getPolicyId() != null) {
            policy = policyRepository.findById(req.getPolicyId())
                    .orElseThrow(() -> new RuntimeException("Policy not found: " + req.getPolicyId()));
        }

        Risk risk = null;
        if (req.getRiskId() != null) {
            risk = riskRepository.findById(req.getRiskId())
                    .orElseThrow(() -> new RuntimeException("Risk not found: " + req.getRiskId()));
        }

        Control c = new Control();
        c.setCode(req.getCode());
        c.setTitle(req.getTitle());
        c.setDescription(req.getDescription());
        c.setRequirement(requirement);
        c.setOwner(owner);
        c.setPolicy(policy);
        c.setRisk(risk);
        c.setEffectivenessScore(req.getEffectivenessScore());
        c.setLastTestedDate(req.getLastTestedDate());

        return toDto(controlRepository.save(c));
    }

    @Transactional
    public ControlDto update(Long id, UpdateControlRequest req) {
        Control c = controlRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Control not found: " + id));

        if (req.getTitle() != null) c.setTitle(req.getTitle());
        if (req.getDescription() != null) c.setDescription(req.getDescription());
        if (req.getEffectivenessScore() != null) c.setEffectivenessScore(req.getEffectivenessScore());
        if (req.getLastTestedDate() != null) c.setLastTestedDate(req.getLastTestedDate());

        return toDto(controlRepository.save(c));
    }

    private ControlDto toDto(Control c) {
        ControlRequirement req = c.getRequirement();
        User owner = c.getOwner();
        Policy p = c.getPolicy();
        Risk r = c.getRisk();

        ControlDto dto = new ControlDto();
        dto.setId(c.getId());
        dto.setCode(c.getCode());
        dto.setTitle(c.getTitle());
        dto.setDescription(c.getDescription());
        dto.setRequirementId(req != null ? req.getId() : null);
        dto.setRequirementReference(req != null ? req.getReference() : null);
        dto.setRequirementTitle(req != null ? req.getTitle() : null);
        dto.setOwnerUsername(owner != null ? owner.getUsername() : null);
        dto.setPolicyId(p != null ? p.getId() : null);
        dto.setPolicyCode(p != null ? p.getCode() : null);
        dto.setRiskId(r != null ? r.getId() : null);
        dto.setRiskCode(r != null ? r.getCode() : null);
        dto.setEffectivenessScore(c.getEffectivenessScore());
        dto.setLastTestedDate(c.getLastTestedDate());
        return dto;
    }
}
