package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.TreatmentPlanRequest;
import com.smartgrc.backend.app.risk.dto.TreatmentPlanResponse;
import com.smartgrc.backend.app.risk.service.RiskTreatmentPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risks")
@RequiredArgsConstructor
public class RiskTreatmentPlanController {

    private final RiskTreatmentPlanService service;

    @PostMapping("/{riskId}/treatments")
    public ResponseEntity<TreatmentPlanResponse> create(
            @PathVariable Long riskId,
            @RequestBody TreatmentPlanRequest req
    ) {
        return ResponseEntity.ok(service.create(riskId, req));
    }

    @GetMapping("/{riskId}/treatments")
    public ResponseEntity<List<TreatmentPlanResponse>> list(@PathVariable Long riskId) {
        return ResponseEntity.ok(service.listByRisk(riskId));
    }

    @PutMapping("/treatments/{planId}")
    public ResponseEntity<TreatmentPlanResponse> update(
            @PathVariable Long planId,
            @RequestBody TreatmentPlanRequest req
    ) {
        return ResponseEntity.ok(service.update(planId, req));
    }

    @DeleteMapping("/treatments/{planId}")
    public ResponseEntity<Void> delete(@PathVariable Long planId) {
        service.delete(planId);
        return ResponseEntity.noContent().build();
    }
}
