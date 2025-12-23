package com.smartgrc.backend.app.dashboard.service;

import com.smartgrc.backend.app.control.dto.EffectivenessGroupCount;
import com.smartgrc.backend.app.control.repository.ControlRepository;
import com.smartgrc.backend.app.dashboard.dto.CountDto;
import com.smartgrc.backend.app.dashboard.dto.HeatmapCell;
import com.smartgrc.backend.app.dashboard.dto.MonthlyTrendDto;
import com.smartgrc.backend.app.dashboard.dto.TopRiskDto;
import com.smartgrc.backend.app.policy.repository.PolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final PolicyRepository policyRepository;
    private final ControlRepository controlRepository;

    // ------------------- RISK -------------------

    @Override
    public List<HeatmapCell> getRiskHeatmap() {
        return Collections.emptyList();
    }

    @Override
    public List<TopRiskDto> getTopInherentRisks(int limit) {
        return Collections.emptyList();
    }

    @Override
    public List<TopRiskDto> getTopResidualRisks(int limit) {
        return Collections.emptyList();
    }

    @Override
    public List<CountDto> getRiskByStatus() {
        // Placeholder until RiskRepository implemented
        return Collections.emptyList();
    }

    @Override
    public List<CountDto> getRiskStatusCounts() {
        // Controller expects this name
        return getRiskByStatus();
    }

    @Override
    public List<MonthlyTrendDto> getRiskTrend(int year) {
        return Collections.emptyList();
    }

    @Override
    public List<MonthlyTrendDto> getRiskTrendLast6Months() {
        return Collections.emptyList();
    }

    // ------------------- POLICY -------------------

    @Override
    public List<CountDto> getPolicyByWorkflowState() {
        return policyRepository.groupByWorkflowState();
    }

    @Override
    public List<CountDto> getPolicyWorkflowCounts() {
        return policyRepository.groupByWorkflowState();
    }

    // ------------------- CONTROLS -------------------

    @Override
    public List<EffectivenessGroupCount> getControlEffectivenessSummary() {
        return controlRepository.groupByEffectivenessScore();
    }
}
