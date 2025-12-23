package com.smartgrc.backend.app.dashboard.service;

import com.smartgrc.backend.app.dashboard.dto.CountDto;
import com.smartgrc.backend.app.dashboard.dto.HeatmapCell;
import com.smartgrc.backend.app.dashboard.dto.MonthlyTrendDto;
import com.smartgrc.backend.app.dashboard.dto.TopRiskDto;
import com.smartgrc.backend.app.control.dto.EffectivenessGroupCount;

import java.util.List;

public interface DashboardService {

    // ----- RISK -----
    List<HeatmapCell> getRiskHeatmap();
    List<TopRiskDto> getTopInherentRisks(int limit);
    List<TopRiskDto> getTopResidualRisks(int limit);

    List<CountDto> getRiskByStatus();
    List<CountDto> getRiskStatusCounts(); // NEW alias for Controller
    List<MonthlyTrendDto> getRiskTrend(int year);
    List<MonthlyTrendDto> getRiskTrendLast6Months();

    // ----- POLICY -----
    List<CountDto> getPolicyByWorkflowState();
    List<CountDto> getPolicyWorkflowCounts();

    // ----- CONTROL -----
    List<EffectivenessGroupCount> getControlEffectivenessSummary(); // FIXED return type
}
