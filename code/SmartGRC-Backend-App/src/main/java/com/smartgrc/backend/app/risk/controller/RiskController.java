package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.risk.dto.RiskRequest;
import com.smartgrc.backend.app.risk.dto.RiskResponse;
import com.smartgrc.backend.app.risk.dto.RiskSearchRequest;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import com.smartgrc.backend.app.risk.service.RiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/risks")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @PostMapping
    public RiskResponse create(@RequestBody RiskRequest request) {
        return riskService.create(request);
    }

    @PutMapping("/{id}")
    public RiskResponse update(@PathVariable Long id,
                               @RequestBody RiskRequest request) {
        return riskService.update(id, request);
    }

    @GetMapping("/{id}")
    public RiskResponse getById(@PathVariable Long id) {
        return riskService.getById(id);
    }

    // --- Assessment update ---
    @PatchMapping("/{id}/assessment")
    public RiskResponse updateAssessment(@PathVariable Long id,
                                         @RequestParam(required = false) Integer likelihood,
                                         @RequestParam(required = false) Integer impact) {
        return riskService.updateAssessment(id, likelihood, impact);
    }

    // --- Controls update ---
    @PatchMapping("/{id}/controls")
    public RiskResponse updateControls(@PathVariable Long id,
                                       @RequestBody List<Long> controlIds) {
        return riskService.updateControls(id, controlIds);
    }

    // --- Treatment update ---
    @PatchMapping("/{id}/treatment")
    public RiskResponse updateTreatment(
            @PathVariable Long id,
            @RequestParam(required = false) String plan,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            @RequestParam(required = false) TreatmentStatus status
    ) {
        return riskService.updateTreatment(id, plan, dueDate, status);
    }

    // --- Status update / close ---
    @PatchMapping("/{id}/status")
    public RiskResponse updateStatus(@PathVariable Long id,
                                     @RequestParam RiskStatus status) {
        return riskService.updateStatus(id, status);
    }

    // --- Search (UC-R6) ---
    @PostMapping("/search")
    public PagedResponse<RiskResponse> search(
            @RequestBody RiskSearchRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return riskService.search(request, page, size);
    }
}
