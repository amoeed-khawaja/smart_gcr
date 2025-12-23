package com.smartgrc.backend.app.policy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PolicyDocumentDTO {
    private Long id;
    private Long policyId;
    private String title;
    private String description;
    private String docType;
    private String originalFileName;
    private String contentType;
    private Long fileSizeBytes;
    private Instant uploadedAt;
    private String uploadedBy;
}
