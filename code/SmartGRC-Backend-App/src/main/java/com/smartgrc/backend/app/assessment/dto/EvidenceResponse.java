package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.EvidenceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * UC-M3: Response for evidence.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvidenceResponse {
    private Long id;
    private Long assessmentItemId;
    private String name;
    private String description;
    private EvidenceType evidenceType;
    private String filePath;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String url;
    private Boolean urlReachable;
    private String urlValidationWarning;
    private Long uploadedById;
    private String uploadedByName;
    private Instant uploadedAt;
    private List<EvidenceTagResponse> tags;
    private Boolean isValidated;
    private Instant createdAt;
    private Instant updatedAt;
}

