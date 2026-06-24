package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC-R7: Summary of a risk for heatmap drill-down.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskSummaryForHeatmap {
    private Long id;
    private String code;
    private String title;
    private Integer likelihood;
    private Integer impact;
    private Integer score;
    private String rating;
    private String status;
    private String ownerName;
    private String categoryTitle;
}

