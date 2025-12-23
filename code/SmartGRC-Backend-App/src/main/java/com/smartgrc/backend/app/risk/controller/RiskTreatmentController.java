package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskTreatmentRequest;
import com.smartgrc.backend.app.risk.dto.RiskTreatmentResponse;
import com.smartgrc.backend.app.risk.service.RiskTreatmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risks/{riskId}/treatment")
@RequiredArgsConstructor
public class RiskTreatmentController {

    private final RiskTreatmentService service;

    @PutMapping
    public RiskTreatmentResponse updateTreatment(
            @PathVariable Long riskId,
            @RequestBody RiskTreatmentRequest request
    ) {
        return service.updateTreatment(riskId, request);
    }

    @GetMapping
    public RiskTreatmentResponse getTreatment(@PathVariable Long riskId) {
        return service.getTreatment(riskId);
    }
}
