package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.ComplianceLevel;
import lombok.Data;

import java.util.List;

/**
 * UC-M2: Request for bulk updating assessment items.
 */
@Data
public class BulkUpdateRequest {
    private Long assessmentId;
    private List<Long> itemIds; // Specific items to update, or null for all
    private ComplianceLevel complianceLevel; // New status
    private String rationale; // Rationale for status change
    private String category; // Filter by category (optional)
    private Long businessUnitId; // Filter by BU (optional)
}

