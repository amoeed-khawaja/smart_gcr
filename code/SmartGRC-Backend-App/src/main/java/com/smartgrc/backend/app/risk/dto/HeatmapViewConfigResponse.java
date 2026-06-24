package com.smartgrc.backend.app.risk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * UC-R7: Response for heatmap view with filtered data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HeatmapViewConfigResponse {
    private RiskHeatmapResponse heatmap; // The heatmap data
    private HeatmapViewConfigRequest filters; // Applied filters
    private Long totalRisks; // Total number of risks in the filtered view
    private List<RiskSummaryForHeatmap> riskSummaries; // Risk summaries for drill-down
}

