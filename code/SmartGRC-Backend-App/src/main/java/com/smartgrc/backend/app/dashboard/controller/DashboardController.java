package com.smartgrc.backend.app.dashboard.controller;

import com.smartgrc.backend.app.control.dto.EffectivenessGroupCount;
import com.smartgrc.backend.app.dashboard.dto.CountDto;
import com.smartgrc.backend.app.dashboard.dto.HeatmapCell;
import com.smartgrc.backend.app.dashboard.dto.MonthlyTrendDto;
import com.smartgrc.backend.app.dashboard.dto.TopRiskDto;
import com.smartgrc.backend.app.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping("/heatmap")
    public List<HeatmapCell> getHeatmap() {
        return service.getRiskHeatmap();
    }

    @GetMapping("/risks/top-inherent")
    public List<TopRiskDto> getTopInherentRisks(@RequestParam(defaultValue = "5") int limit) {
        return service.getTopInherentRisks(limit);
    }

    @GetMapping("/risks/top-residual")
    public List<TopRiskDto> getTopResidualRisks(@RequestParam(defaultValue = "5") int limit) {
        return service.getTopResidualRisks(limit);
    }

    @GetMapping("/risks/status")
    public List<CountDto> getRiskStatusCounts() {
        return service
                .getRiskStatusCounts();
    }

    @GetMapping("/risks/trend")
    public List<MonthlyTrendDto> getRiskTrendLast6Months() {
        return service.getRiskTrendLast6Months();
    }

    @GetMapping("/policies/workflow")
    public List<CountDto> getPolicyWorkflowCounts() {
        return service.getPolicyWorkflowCounts();
    }

    @GetMapping("/controls/effectiveness")
    public List<EffectivenessGroupCount> getControlEffectivenessSummary() {
        return service.getControlEffectivenessSummary();
    }
}
