package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskHeatmapResponse;
import com.smartgrc.backend.app.risk.dto.RiskReportRowView;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.service.RiskReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risk/reports")
public class RiskReportController {

    private final RiskReportService service;

    public RiskReportController(RiskReportService service) {
        this.service = service;
    }

    // ✅ FIX: return projection type
    @GetMapping("/risk-register")
    public List<RiskReportRowView> getRiskRegister() {
        return service.getRiskRegister();
    }

    // ✅ FIX: do NOT pass List<RiskReportRow> anywhere; call service exporter
    @GetMapping("/risk-register/excel")
    public ResponseEntity<byte[]> exportRiskRegisterExcel() {
        byte[] file = service.exportRiskRegisterExcel();
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=risk-register.xlsx")
                .body(file);
    }

    @GetMapping("/risk-register/pdf")
    public ResponseEntity<byte[]> exportRiskRegisterPdf() {
        byte[] file = service.exportRiskRegisterPdf();
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=risk-register.pdf")
                .body(file);
    }

    @GetMapping("/heatmap")
    public ResponseEntity<RiskHeatmapResponse> heatmap(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) RiskStatus status) {
        return ResponseEntity.ok(service.getHeatmap(categoryId, ownerId, status));
    }

    // UC-R7: Enhanced heatmap with filtering
    @PostMapping("/heatmap/filtered")
    public ResponseEntity<com.smartgrc.backend.app.risk.dto.HeatmapViewConfigResponse> getFilteredHeatmap(
            @RequestBody com.smartgrc.backend.app.risk.dto.HeatmapViewConfigRequest config) {
        return ResponseEntity.ok(service.getFilteredHeatmap(config));
    }
}
