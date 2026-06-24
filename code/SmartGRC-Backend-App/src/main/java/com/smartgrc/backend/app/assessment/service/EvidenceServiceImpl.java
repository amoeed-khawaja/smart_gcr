package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.EvidenceRequest;
import com.smartgrc.backend.app.assessment.dto.EvidenceResponse;
import com.smartgrc.backend.app.assessment.dto.EvidenceTagResponse;
import com.smartgrc.backend.app.assessment.entity.*;
import com.smartgrc.backend.app.assessment.repository.*;
import com.smartgrc.backend.app.user.entity.User;
import com.smartgrc.backend.app.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URL;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-M3: Implementation for evidence management.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class EvidenceServiceImpl implements EvidenceService {

    private final EvidenceRepository evidenceRepository;
    private final EvidenceTagRepository evidenceTagRepository;
    private final AssessmentItemRepository assessmentItemRepository;
    private final UserRepository userRepository;

    @Override
    public EvidenceResponse createEvidence(Long assessmentItemId, EvidenceRequest request, Long currentUserId) {
        AssessmentItem item = assessmentItemRepository.findById(assessmentItemId)
                .orElseThrow(() -> new EntityNotFoundException("Assessment item not found: " + assessmentItemId));

        User uploadedBy = currentUserId != null
                ? userRepository.findById(currentUserId).orElse(null)
                : null;

        Evidence evidence = Evidence.builder()
                .assessmentItem(item)
                .name(request.getName())
                .description(request.getDescription())
                .evidenceType(request.getEvidenceType())
                .url(request.getUrl())
                .uploadedBy(uploadedBy)
                .uploadedAt(Instant.now())
                .build();

        // UC-M3: Validate URL if provided
        if (request.getEvidenceType() == EvidenceType.URL && request.getUrl() != null) {
            boolean reachable = validateUrl(request.getUrl());
            evidence.setUrlReachable(reachable);
            if (!reachable) {
                evidence.setUrlValidationWarning("URL may be unreachable, but saving anyway");
            }
        }

        // Add tags
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            List<EvidenceTag> tags = evidenceTagRepository.findAllById(request.getTagIds());
            evidence.setTags(new java.util.HashSet<>(tags));
        }

        Evidence saved = evidenceRepository.save(evidence);
        return toResponse(saved);
    }

    @Override
    public EvidenceResponse updateEvidence(Long evidenceId, EvidenceRequest request) {
        Evidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new EntityNotFoundException("Evidence not found: " + evidenceId));

        if (request.getName() != null) {
            evidence.setName(request.getName());
        }
        if (request.getDescription() != null) {
            evidence.setDescription(request.getDescription());
        }
        if (request.getUrl() != null) {
            evidence.setUrl(request.getUrl());
            if (evidence.getEvidenceType() == EvidenceType.URL) {
                boolean reachable = validateUrl(request.getUrl());
                evidence.setUrlReachable(reachable);
                if (!reachable) {
                    evidence.setUrlValidationWarning("URL may be unreachable, but saving anyway");
                }
            }
        }

        // Update tags
        if (request.getTagIds() != null) {
            List<EvidenceTag> tags = evidenceTagRepository.findAllById(request.getTagIds());
            evidence.setTags(new java.util.HashSet<>(tags));
        }

        Evidence saved = evidenceRepository.save(evidence);
        return toResponse(saved);
    }

    @Override
    public void deleteEvidence(Long evidenceId) {
        evidenceRepository.deleteById(evidenceId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvidenceResponse> getEvidenceByItem(Long assessmentItemId) {
        List<Evidence> evidences = evidenceRepository.findByAssessmentItemIdOrderByUploadedAtDesc(assessmentItemId);
        return evidences.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EvidenceResponse getEvidenceById(Long evidenceId) {
        Evidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new EntityNotFoundException("Evidence not found: " + evidenceId));
        return toResponse(evidence);
    }

    @Override
    public EvidenceTagResponse createTag(String name, String description, String color) {
        EvidenceTag tag = EvidenceTag.builder()
                .name(name)
                .description(description)
                .color(color != null ? color : "#808080")
                .build();
        EvidenceTag saved = evidenceTagRepository.save(tag);
        return EvidenceTagResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .description(saved.getDescription())
                .color(saved.getColor())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvidenceTagResponse> getAllTags() {
        return evidenceTagRepository.findAll().stream()
                .map(tag -> EvidenceTagResponse.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .description(tag.getDescription())
                        .color(tag.getColor())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EvidenceTagResponse getTagById(Long tagId) {
        EvidenceTag tag = evidenceTagRepository.findById(tagId)
                .orElseThrow(() -> new EntityNotFoundException("Evidence tag not found: " + tagId));
        return EvidenceTagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .description(tag.getDescription())
                .color(tag.getColor())
                .build();
    }

    private EvidenceResponse toResponse(Evidence evidence) {
        List<EvidenceTagResponse> tags = evidence.getTags() != null
                ? evidence.getTags().stream()
                        .map(tag -> EvidenceTagResponse.builder()
                                .id(tag.getId())
                                .name(tag.getName())
                                .description(tag.getDescription())
                                .color(tag.getColor())
                                .build())
                        .collect(Collectors.toList())
                : List.of();

        return EvidenceResponse.builder()
                .id(evidence.getId())
                .assessmentItemId(evidence.getAssessmentItem().getId())
                .name(evidence.getName())
                .description(evidence.getDescription())
                .evidenceType(evidence.getEvidenceType())
                .filePath(evidence.getFilePath())
                .fileName(evidence.getFileName())
                .fileType(evidence.getFileType())
                .fileSize(evidence.getFileSize())
                .url(evidence.getUrl())
                .urlReachable(evidence.getUrlReachable())
                .urlValidationWarning(evidence.getUrlValidationWarning())
                .uploadedById(evidence.getUploadedBy() != null ? evidence.getUploadedBy().getId() : null)
                .uploadedByName(evidence.getUploadedBy() != null ? evidence.getUploadedBy().getUsername() : null)
                .uploadedAt(evidence.getUploadedAt())
                .tags(tags)
                .isValidated(evidence.getIsValidated())
                .createdAt(evidence.getCreatedAt())
                .updatedAt(evidence.getUpdatedAt())
                .build();
    }

    // UC-M3: Validate URL (basic check)
    private boolean validateUrl(String urlString) {
        try {
            URL url = new URL(urlString);
            url.toURI();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

