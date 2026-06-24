package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.RiskStatus;
import lombok.Data;

import java.time.LocalDate;

/**
 * UC-R7: Request for heatmap view configuration (filtering).
 */
@Data
public class HeatmapViewConfigRequest {
    private Long programId; // Filter by program
    private String businessUnit; // Filter by business unit (if implemented)
    private LocalDate fromDate; // Filter risks created/updated from this date
    private LocalDate toDate; // Filter risks created/updated to this date
    private Long categoryId; // Filter by risk category
    private Long ownerId; // Filter by risk owner
    private RiskStatus status; // Filter by risk status
    private String assessmentType; // "INHERENT" or "RESIDUAL" - which assessment to use for heatmap
    private Boolean includeArchived; // Whether to include archived risks (default: false)
}

