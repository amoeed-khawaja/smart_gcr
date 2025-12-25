package com.smartgrc.backend.app.control.service;

import com.smartgrc.backend.app.control.dto.ControlImplementationRequest;
import com.smartgrc.backend.app.control.dto.ControlImplementationResponse;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.control.entity.ControlEnums;
import com.smartgrc.backend.app.control.entity.ControlImplementation;
import com.smartgrc.backend.app.control.repository.ControlImplementationRepository;
import com.smartgrc.backend.app.control.repository.ControlRepository;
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
public class ControlImplementationServiceImpl implements ControlImplementationService {

    private final ControlRepository controlRepository;
    private final ControlImplementationRepository implementationRepository;
    private final UserRepository userRepository;

    @Override
    public ControlImplementationResponse createImplementation(Long controlId, ControlImplementationRequest request) {
        Control control = controlRepository.findById(controlId)
                .orElseThrow(() -> new EntityNotFoundException("Control not found"));

        ControlImplementation impl = new ControlImplementation();
        impl.setControl(control);
        impl.setName(request.getName());
        impl.setDescription(request.getDescription());
        impl.setRelatedAssets(request.getRelatedAssets());
        impl.setStatus(request.getStatus());
        impl.setEvidenceLinks(request.getEvidenceLinks());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Implementation owner not found"));
            impl.setOwner(owner);
        }

        ControlImplementation saved = implementationRepository.save(impl);
        
        // UC-C2: Recalculate control effectiveness when implementation is created
        control.computeEffectiveness();
        controlRepository.save(control);
        
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ControlImplementationResponse> getImplementations(Long controlId) {
        List<ControlImplementation> list = implementationRepository.findByControlId(controlId);
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public ControlImplementationResponse updateImplementation(Long controlId, Long implId, ControlImplementationRequest request) {
        ControlImplementation impl = implementationRepository.findById(implId)
                .orElseThrow(() -> new EntityNotFoundException("Implementation not found"));

        // Optional sanity check
        if (!impl.getControl().getId().equals(controlId)) {
            throw new IllegalArgumentException("Implementation does not belong to this control");
        }

        // UC-C3: Validate status transition
        if (request.getStatus() != null && !request.getStatus().equals(impl.getStatus())) {
            validateStatusTransition(impl.getStatus(), request.getStatus());
        }

        if (request.getName() != null) impl.setName(request.getName());
        if (request.getDescription() != null) impl.setDescription(request.getDescription());
        if (request.getRelatedAssets() != null) impl.setRelatedAssets(request.getRelatedAssets());
        if (request.getStatus() != null) {
            // UC-C3: Log status change for audit trail
            ControlEnums.ImplementationStatus oldStatus = impl.getStatus();
            impl.setStatus(request.getStatus());
            if (oldStatus != null && !oldStatus.equals(request.getStatus())) {
                System.out.println(String.format(
                    "Implementation status changed: %s -> %s (Implementation ID: %d, Control: %s)",
                    oldStatus, request.getStatus(), implId, impl.getControl().getCode()
                ));
            }
        }
        if (request.getEvidenceLinks() != null) impl.setEvidenceLinks(request.getEvidenceLinks());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Implementation owner not found"));
            impl.setOwner(owner);
        }

        ControlImplementation saved = implementationRepository.save(impl);
        
        // UC-C2/UC-C3: Recalculate control effectiveness when implementation is updated
        Control control = impl.getControl();
        control.computeEffectiveness();
        controlRepository.save(control);
        
        return toResponse(saved);
    }

    /**
     * UC-C3: Validates status transitions for implementations.
     * Business Rule: Retired implementations preserve historical linkage but cannot be reactivated.
     */
    private void validateStatusTransition(ControlEnums.ImplementationStatus currentStatus, 
                                         ControlEnums.ImplementationStatus newStatus) {
        if (currentStatus == null) {
            return; // Allow any status for new implementations
        }

        // Cannot reactivate retired implementations (preserve history)
        if (currentStatus == ControlEnums.ImplementationStatus.RETIRED && 
            newStatus != ControlEnums.ImplementationStatus.RETIRED) {
            throw new IllegalArgumentException(
                "Cannot change status from RETIRED. Retired implementations preserve historical linkage " +
                "for audits and cannot be reactivated. Create a new implementation if needed."
            );
        }

        // All other transitions are allowed (PLANNED -> IN_PROGRESS -> IN_PLACE -> RETIRED)
        // This allows flexibility while preventing reactivation of retired items
    }

    @Override
    public void deleteImplementation(Long controlId, Long implId) {
        ControlImplementation impl = implementationRepository.findById(implId)
                .orElseThrow(() -> new EntityNotFoundException("Implementation not found"));

        if (!impl.getControl().getId().equals(controlId)) {
            throw new IllegalArgumentException("Implementation does not belong to this control");
        }

        Control control = impl.getControl();
        implementationRepository.delete(impl);
        
        // UC-C2: Recalculate control effectiveness when implementation is deleted
        control.computeEffectiveness();
        controlRepository.save(control);
    }

    // --------------------------------------------------------------------
    // UC-C3: RETIRE IMPLEMENTATION (Preserve Historical Linkage)
    // --------------------------------------------------------------------
    @Override
    public ControlImplementationResponse retireImplementation(Long controlId, Long implId, String reason) {
        ControlImplementation impl = implementationRepository.findById(implId)
                .orElseThrow(() -> new EntityNotFoundException("Implementation not found"));

        if (!impl.getControl().getId().equals(controlId)) {
            throw new IllegalArgumentException("Implementation does not belong to this control");
        }

        // Validate current status
        if (impl.getStatus() == ControlEnums.ImplementationStatus.RETIRED) {
            throw new IllegalArgumentException("Implementation is already retired");
        }

        // UC-C3: Retire implementation (preserve historical linkage for audits)
        ControlEnums.ImplementationStatus oldStatus = impl.getStatus();
        impl.setStatus(ControlEnums.ImplementationStatus.RETIRED);
        
        // Log retirement for audit trail
        System.out.println(String.format(
            "Implementation retired: %s -> RETIRED (Implementation ID: %d, Control: %s, Reason: %s)",
            oldStatus, implId, impl.getControl().getCode(), reason != null ? reason : "No reason provided"
        ));

        // Optionally store retirement reason in evidence links or description
        if (reason != null && !reason.isBlank()) {
            String currentEvidence = impl.getEvidenceLinks() != null ? impl.getEvidenceLinks() : "";
            String retirementNote = String.format("[RETIRED: %s]", reason);
            impl.setEvidenceLinks(currentEvidence.isEmpty() ? retirementNote : currentEvidence + "; " + retirementNote);
        }

        ControlImplementation saved = implementationRepository.save(impl);
        
        // Recalculate control effectiveness
        Control control = impl.getControl();
        control.computeEffectiveness();
        controlRepository.save(control);
        
        return toResponse(saved);
    }

    private ControlImplementationResponse toResponse(ControlImplementation impl) {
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
                .workflowStatus(impl.getWorkflowStatus()) // UC-C4
                .evidenceLinks(impl.getEvidenceLinks())
                .createdAt(impl.getCreatedAt())
                .updatedAt(impl.getUpdatedAt())
                .build();
    }
}
