package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskMonitoringEventResponse;
import com.smartgrc.backend.app.risk.repository.RiskMonitoringEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risks")
@RequiredArgsConstructor
public class RiskMonitoringController {

    private final RiskMonitoringEventRepository repo;

    @GetMapping("/{riskId}/monitoring")
    public List<RiskMonitoringEventResponse> getMonitoring(@PathVariable Long riskId) {

        return repo.findByRisk_Id(riskId).stream()
                .map(e -> RiskMonitoringEventResponse.builder()
                        .id(e.getId())
                        .previousStatus(e.getPreviousStatus())
                        .currentStatus(e.getCurrentStatus())
                        .previousResidualScore(e.getPreviousResidualScore())
                        .currentResidualScore(e.getCurrentResidualScore())
                        .triggerReason(e.getTriggerReason())
                        .recordedAt(e.getRecordedAt())
                        .build())
                .toList();
    }
}
