package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.EvidenceType;
import lombok.Data;

import java.util.List;

/**
 * UC-M3: Request for creating/updating evidence.
 */
@Data
public class EvidenceRequest {
    private String name;
    private String description;
    private EvidenceType evidenceType;
    private String url; // For URL type
    private List<Long> tagIds; // Evidence tag IDs
}

