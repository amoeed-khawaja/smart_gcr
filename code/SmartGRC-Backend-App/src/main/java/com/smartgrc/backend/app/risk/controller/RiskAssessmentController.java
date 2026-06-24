package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskAssessmentResponse;
import com.smartgrc.backend.app.risk.dto.RiskMatrixConfigResponse;
import com.smartgrc.backend.app.risk.entity.AssessmentType;
import com.smartgrc.backend.app.risk.service.RiskAssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC-R3: Controller for risk assessments and matrix configuration.
 */
@RestController
@RequestMapping("/api/risks/assessments")
@RequiredArgsConstructor
public class RiskAssessmentController {

    private final RiskAssessmentService assessmentService;

    // ---------------------------------------------------------------------
    // Assessment Recording
    // ---------------------------------------------------------------------

    @PostMapping("/{riskId}/inherent")
    public ResponseEntity<RiskAssessmentResponse> recordInherentAssessment(
            @PathVariable Long riskId,
            @RequestParam Integer likelihood,
            @RequestParam Integer impact,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) Long assessedById) {
        return ResponseEntity.ok(assessmentService.recordInherentAssessment(riskId, likelihood, impact, notes, assessedById));
    }

    // UC-R5: Record residual assessment
    @PostMapping("/{riskId}/residual")
    public ResponseEntity<RiskAssessmentResponse> recordResidualAssessment(
            @PathVariable Long riskId,
            @RequestParam Integer likelihood,
            @RequestParam Integer impact,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) Long assessedById) {
        return ResponseEntity.ok(assessmentService.recordResidualAssessment(riskId, likelihood, impact, notes, assessedById));
    }

    @GetMapping("/{riskId}/history")
    public ResponseEntity<List<RiskAssessmentResponse>> getAssessmentHistory(
            @PathVariable Long riskId,
            @RequestParam(required = false) AssessmentType type) {
        if (type != null) {
            return ResponseEntity.ok(assessmentService.getAssessmentHistory(riskId, type));
        } else {
            return ResponseEntity.ok(assessmentService.getAllAssessmentHistory(riskId));
        }
    }

    // ---------------------------------------------------------------------
    // Matrix Configuration
    // ---------------------------------------------------------------------

    @GetMapping("/matrix-config/active")
    public ResponseEntity<RiskMatrixConfigResponse> getActiveMatrixConfig() {
        return ResponseEntity.ok(assessmentService.getActiveMatrixConfig());
    }

    @PostMapping("/matrix-config")
    public ResponseEntity<RiskMatrixConfigResponse> createMatrixConfig(
            @RequestBody RiskMatrixConfigResponse config) {
        return ResponseEntity.ok(assessmentService.createMatrixConfig(config));
    }

    @PutMapping("/matrix-config/{id}")
    public ResponseEntity<RiskMatrixConfigResponse> updateMatrixConfig(
            @PathVariable Long id,
            @RequestBody RiskMatrixConfigResponse config) {
        return ResponseEntity.ok(assessmentService.updateMatrixConfig(id, config));
    }

    @PostMapping("/matrix-config/{id}/activate")
    public ResponseEntity<Void> setActiveMatrixConfig(@PathVariable Long id) {
        assessmentService.setActiveMatrixConfig(id);
        return ResponseEntity.noContent().build();
    }
}

