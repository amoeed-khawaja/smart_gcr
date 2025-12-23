package com.smartgrc.backend.app.control.service;

import com.smartgrc.backend.app.control.dto.ControlImplementationRequest;
import com.smartgrc.backend.app.control.dto.ControlImplementationResponse;
import com.smartgrc.backend.app.control.entity.Control;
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

        if (request.getName() != null) impl.setName(request.getName());
        impl.setDescription(request.getDescription());
        impl.setRelatedAssets(request.getRelatedAssets());
        if (request.getStatus() != null) impl.setStatus(request.getStatus());
        impl.setEvidenceLinks(request.getEvidenceLinks());

        if (request.getOwnerId() != null) {
            User owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Implementation owner not found"));
            impl.setOwner(owner);
        }

        ControlImplementation saved = implementationRepository.save(impl);
        return toResponse(saved);
    }

    @Override
    public void deleteImplementation(Long controlId, Long implId) {
        ControlImplementation impl = implementationRepository.findById(implId)
                .orElseThrow(() -> new EntityNotFoundException("Implementation not found"));

        if (!impl.getControl().getId().equals(controlId)) {
            throw new IllegalArgumentException("Implementation does not belong to this control");
        }

        implementationRepository.delete(impl);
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
                .evidenceLinks(impl.getEvidenceLinks())
                .createdAt(impl.getCreatedAt())
                .updatedAt(impl.getUpdatedAt())
                .build();
    }
}
