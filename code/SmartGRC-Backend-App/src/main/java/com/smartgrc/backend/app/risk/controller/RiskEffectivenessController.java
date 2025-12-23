package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskEffectivenessSummaryDto;
import com.smartgrc.backend.app.risk.service.RiskEffectivenessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risks/{riskId}/effectiveness")
@RequiredArgsConstructor
public class RiskEffectivenessController {

    private final RiskEffectivenessService service;

    @GetMapping
    public RiskEffectivenessSummaryDto getSummary(@PathVariable Long riskId) {
        return service.getEffectivenessSummary(riskId);
    }
}