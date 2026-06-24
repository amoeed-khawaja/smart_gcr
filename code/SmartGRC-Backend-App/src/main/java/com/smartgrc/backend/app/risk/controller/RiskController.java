package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.common.dto.PagedResponse;
import com.smartgrc.backend.app.risk.dto.*;
import com.smartgrc.backend.app.risk.entity.RiskStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentStatus;
import com.smartgrc.backend.app.risk.entity.TreatmentType;
import com.smartgrc.backend.app.risk.service.RiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/risks")
@CrossOrigin(origins = "http://localhost:3000")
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

    @GetMapping
    public List<RiskResponse> getAll() {
        try {
            // Use search with empty criteria to get all risks
            RiskSearchRequest emptyRequest = new RiskSearchRequest();
            emptyRequest.setPage(0);
            emptyRequest.setSize(1000); // Large size to get all
            return riskService.search(emptyRequest, 0, 1000).getContent();
        } catch (Exception e) {
            // If there's a data integrity issue (e.g., missing categories), 
            // return empty list and log the error
            System.err.println("Error loading risks: " + e.getMessage());
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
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

    // ---------------------------------------------------------------------
    // UC-R1: Enhanced Risk Lifecycle Management
    // ---------------------------------------------------------------------

    @PostMapping("/{id}/treatment/select")
    public RiskResponse selectTreatment(
            @PathVariable Long id,
            @RequestParam TreatmentType treatmentType,
            @RequestParam(required = false) String plan,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            @RequestParam(required = false) String justification) {
        return riskService.selectTreatment(id, treatmentType, plan, dueDate, justification);
    }

    @PostMapping("/{id}/mitigations")
    public RiskMitigationResponse addMitigation(
            @PathVariable Long id,
            @RequestBody RiskMitigationRequest request) {
        return riskService.addMitigation(id, request);
    }

    @DeleteMapping("/{riskId}/mitigations/{mitigationId}")
    public void removeMitigation(
            @PathVariable Long riskId,
            @PathVariable Long mitigationId) {
        riskService.removeMitigation(riskId, mitigationId);
    }

    @GetMapping("/{id}/mitigations")
    public List<RiskMitigationResponse> getMitigations(@PathVariable Long id) {
        return riskService.getMitigations(id);
    }

    // ---------------------------------------------------------------------
    // UC-R4: Search Available Implementations for Mitigation
    // ---------------------------------------------------------------------

    @GetMapping("/mitigations/available-implementations")
    public List<AvailableImplementationResponse> searchAvailableImplementations(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long controlId) {
        return riskService.searchAvailableImplementations(query, controlId);
    }

    @PatchMapping("/{id}/residual-assessment")
    public RiskResponse updateResidualAssessment(
            @PathVariable Long id,
            @RequestParam(required = false) Integer likelihood,
            @RequestParam(required = false) Integer impact) {
        return riskService.updateResidualAssessment(id, likelihood, impact);
    }

    // ---------------------------------------------------------------------
    // UC-R5: Rate Residual Risk
    // ---------------------------------------------------------------------

    @PostMapping("/{id}/residual-assessment/record")
    public RiskResponse recordResidualAssessment(
            @PathVariable Long id,
            @RequestBody ResidualAssessmentRequest request) {
        return riskService.recordResidualAssessment(id, request);
    }

    // ---------------------------------------------------------------------
    // UC-R2: Risk Register Management
    // ---------------------------------------------------------------------

    @PostMapping("/{id}/close")
    public RiskResponse closeRisk(
            @PathVariable Long id,
            @RequestParam String rationale) {
        return riskService.closeRisk(id, rationale);
    }

    @PostMapping("/{id}/archive")
    public RiskResponse archiveRisk(@PathVariable Long id) {
        return riskService.archiveRisk(id);
    }

    @PostMapping("/{id}/unarchive")
    public RiskResponse unarchiveRisk(@PathVariable Long id) {
        return riskService.unarchiveRisk(id);
    }

    @PostMapping("/{id}/links")
    public RiskLinkResponse addLink(
            @PathVariable Long id,
            @RequestBody RiskLinkRequest request) {
        return riskService.addLink(id, request);
    }

    @DeleteMapping("/{riskId}/links/{linkId}")
    public void removeLink(
            @PathVariable Long riskId,
            @PathVariable Long linkId) {
        riskService.removeLink(riskId, linkId);
    }

    @GetMapping("/{id}/links")
    public List<RiskLinkResponse> getLinks(@PathVariable Long id) {
        return riskService.getLinks(id);
    }
}
