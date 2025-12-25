package com.smartgrc.backend.app.standard.controller;

import com.smartgrc.backend.app.standard.dto.StandardRequest;
import com.smartgrc.backend.app.standard.dto.StandardRequirementRequest;
import com.smartgrc.backend.app.standard.dto.StandardResponse;
import com.smartgrc.backend.app.standard.service.StandardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/standards")
@RequiredArgsConstructor
public class StandardController {

    private final StandardService standardService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> createStandard(@RequestBody StandardRequest request) {
        return ResponseEntity.ok(standardService.createStandard(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> updateStandard(@PathVariable Long id,
                                                           @RequestBody StandardRequest request) {
        return ResponseEntity.ok(standardService.updateStandard(id, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER', 'RISK_MANAGER', 'AUDITOR')")
    public ResponseEntity<List<StandardResponse>> getAllStandards(
            @RequestParam(name = "activeOnly", defaultValue = "true") boolean activeOnly) {
        return ResponseEntity.ok(standardService.getAllStandards(activeOnly));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER', 'RISK_MANAGER', 'AUDITOR')")
    public ResponseEntity<StandardResponse> getStandard(@PathVariable Long id) {
        return ResponseEntity.ok(standardService.getStandard(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN')")
    public ResponseEntity<Void> deactivateStandard(@PathVariable Long id) {
        standardService.deactivateStandard(id);
        return ResponseEntity.noContent().build();
    }

    // Requirements

    @PostMapping("/{standardId}/requirements")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> addRequirement(@PathVariable Long standardId,
                                                           @RequestBody StandardRequirementRequest request) {
        return ResponseEntity.ok(standardService.addRequirement(standardId, request));
    }

    @PutMapping("/{standardId}/requirements/{requirementId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> updateRequirement(@PathVariable Long standardId,
                                                              @PathVariable Long requirementId,
                                                              @RequestBody StandardRequirementRequest request) {
        return ResponseEntity.ok(standardService.updateRequirement(standardId, requirementId, request));
    }

    @DeleteMapping("/{standardId}/requirements/{requirementId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> removeRequirement(@PathVariable Long standardId,
                                                              @PathVariable Long requirementId) {
        return ResponseEntity.ok(standardService.removeRequirement(standardId, requirementId));
    }

    // Activate/Publish Standard (UC-P2)
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN', 'COMPLIANCE_OFFICER')")
    public ResponseEntity<StandardResponse> activateStandard(@PathVariable Long id) {
        StandardRequest request = new StandardRequest();
        request.setActive(true);
        return ResponseEntity.ok(standardService.updateStandard(id, request));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'GRC_ADMIN')")
    public ResponseEntity<StandardResponse> deactivateStandardEndpoint(@PathVariable Long id) {
        standardService.deactivateStandard(id);
        StandardResponse response = standardService.getStandard(id);
        return ResponseEntity.ok(response);
    }
}
