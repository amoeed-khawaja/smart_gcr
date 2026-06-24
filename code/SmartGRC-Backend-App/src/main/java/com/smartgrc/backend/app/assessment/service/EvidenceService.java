package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.EvidenceRequest;
import com.smartgrc.backend.app.assessment.dto.EvidenceResponse;
import com.smartgrc.backend.app.assessment.dto.EvidenceTagResponse;

import java.util.List;

/**
 * UC-M3: Service for managing evidence.
 */
public interface EvidenceService {
    EvidenceResponse createEvidence(Long assessmentItemId, EvidenceRequest request, Long currentUserId);
    EvidenceResponse updateEvidence(Long evidenceId, EvidenceRequest request);
    void deleteEvidence(Long evidenceId);
    List<EvidenceResponse> getEvidenceByItem(Long assessmentItemId);
    EvidenceResponse getEvidenceById(Long evidenceId);
    
    // Evidence tags
    EvidenceTagResponse createTag(String name, String description, String color);
    List<EvidenceTagResponse> getAllTags();
    EvidenceTagResponse getTagById(Long tagId);
}

