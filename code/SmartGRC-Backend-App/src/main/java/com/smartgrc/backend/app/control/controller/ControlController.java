package com.smartgrc.backend.app.control.controller;

import com.smartgrc.backend.app.control.dto.*;
import com.smartgrc.backend.app.control.service.ControlService;
import com.smartgrc.backend.app.control.service.ControlImplementationService;
import com.smartgrc.backend.app.control.service.ControlApprovalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/controls")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class ControlController {

    private final ControlService controlService;
    private final ControlImplementationService implementationService;
    private final ControlApprovalService approvalService;

    // CREATE
    @PostMapping
    public ResponseEntity<ControlResponse> createControl(@Valid @RequestBody ControlRequest request) {
        return ResponseEntity.ok(controlService.createControl(request));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ControlResponse> updateControl(
            @PathVariable Long id,
            @Valid @RequestBody ControlRequest request) {

        return ResponseEntity.ok(controlService.updateControl(id, request));
    }

    // GET by ID
    @GetMapping("/{id}")
    public ResponseEntity<ControlResponse> getControl(@PathVariable Long id) {
        return ResponseEntity.ok(controlService.getControl(id));
    }

    // LIST
    @GetMapping
    public ResponseEntity<List<ControlResponse>> getAllControls() {
        return ResponseEntity.ok(controlService.getAllControls());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteControl(@PathVariable Long id) {
        controlService.deleteControl(id);
        return ResponseEntity.noContent().build();
    }

    // ADD MAPPINGS
    @PostMapping("/{id}/mappings")
    public ResponseEntity<ControlResponse> addMappings(
            @PathVariable Long id,
            @RequestBody ControlMappingRequest request) {

        return ResponseEntity.ok(controlService.addMappings(id, request));
    }

    // REMOVE MAPPING
    @DeleteMapping("/{controlId}/mappings/{mappingId}")
    public ResponseEntity<ControlResponse> removeMapping(
            @PathVariable Long controlId,
            @PathVariable Long mappingId) {

        return ResponseEntity.ok(controlService.removeMapping(controlId, mappingId));
    }

    // ---------------------------------------------------------------------
    // IMPLEMENTATIONS (UC-C2)
    // ---------------------------------------------------------------------
    @GetMapping("/{id}/implementations")
    public ResponseEntity<List<ControlImplementationResponse>> getImplementations(
            @PathVariable Long id) {
        return ResponseEntity.ok(implementationService.getImplementations(id));
    }

    @PostMapping("/{controlId}/implementations")
    public ResponseEntity<ControlImplementationResponse> createImplementation(
            @PathVariable Long controlId,
            @Valid @RequestBody ControlImplementationRequest request) {
        return ResponseEntity.ok(implementationService.createImplementation(controlId, request));
    }

    @GetMapping("/{controlId}/implementations/{implId}")
    public ResponseEntity<ControlImplementationResponse> getImplementation(
            @PathVariable Long controlId,
            @PathVariable Long implId) {
        // Get all implementations and find the one with matching ID
        List<ControlImplementationResponse> implementations = implementationService.getImplementations(controlId);
        ControlImplementationResponse impl = implementations.stream()
                .filter(i -> i.getId().equals(implId))
                .findFirst()
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Implementation not found"));
        return ResponseEntity.ok(impl);
    }

    @PutMapping("/{controlId}/implementations/{implId}")
    public ResponseEntity<ControlImplementationResponse> updateImplementation(
            @PathVariable Long controlId,
            @PathVariable Long implId,
            @Valid @RequestBody ControlImplementationRequest request) {
        return ResponseEntity.ok(implementationService.updateImplementation(controlId, implId, request));
    }

    @DeleteMapping("/{controlId}/implementations/{implId}")
    public ResponseEntity<Void> deleteImplementation(
            @PathVariable Long controlId,
            @PathVariable Long implId) {
        implementationService.deleteImplementation(controlId, implId);
        return ResponseEntity.noContent().build();
    }

    // UC-C3: Retire Implementation (Preserve Historical Linkage)
    @PostMapping("/{controlId}/implementations/{implId}/retire")
    public ResponseEntity<ControlImplementationResponse> retireImplementation(
            @PathVariable Long controlId,
            @PathVariable Long implId,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(implementationService.retireImplementation(controlId, implId, reason));
    }

    // ---------------------------------------------------------------------
    // APPROVAL WORKFLOW (UC-C4)
    // ---------------------------------------------------------------------
    @PostMapping("/{controlId}/approvals/submit")
    public ResponseEntity<ApprovalResponse> submitControlForApproval(
            @PathVariable Long controlId,
            @Valid @RequestBody ApprovalRequest request,
            @RequestParam Long requestedById) {
        return ResponseEntity.ok(approvalService.submitForApproval(controlId, null, request, requestedById));
    }

    @PostMapping("/{controlId}/implementations/{implId}/approvals/submit")
    public ResponseEntity<ApprovalResponse> submitImplementationForApproval(
            @PathVariable Long controlId,
            @PathVariable Long implId,
            @Valid @RequestBody ApprovalRequest request,
            @RequestParam Long requestedById) {
        return ResponseEntity.ok(approvalService.submitForApproval(null, implId, request, requestedById));
    }

    @PostMapping("/approvals/{approvalId}/decide")
    public ResponseEntity<ApprovalResponse> makeApprovalDecision(
            @PathVariable Long approvalId,
            @Valid @RequestBody ApprovalDecisionRequest request,
            @RequestParam Long approverId) {
        return ResponseEntity.ok(approvalService.makeDecision(approvalId, request, approverId));
    }

    @GetMapping("/approvals/pending")
    public ResponseEntity<List<ApprovalResponse>> getPendingApprovals(
            @RequestParam Long approverId) {
        return ResponseEntity.ok(approvalService.getPendingApprovals(approverId));
    }

    @GetMapping("/{controlId}/approvals/history")
    public ResponseEntity<List<ApprovalResponse>> getControlApprovalHistory(
            @PathVariable Long controlId) {
        return ResponseEntity.ok(approvalService.getApprovalHistory(controlId, null));
    }

    @GetMapping("/{controlId}/implementations/{implId}/approvals/history")
    public ResponseEntity<List<ApprovalResponse>> getImplementationApprovalHistory(
            @PathVariable Long controlId,
            @PathVariable Long implId) {
        return ResponseEntity.ok(approvalService.getApprovalHistory(null, implId));
    }

    @GetMapping("/{controlId}/approvals/current")
    public ResponseEntity<ApprovalResponse> getCurrentControlApproval(
            @PathVariable Long controlId) {
        ApprovalResponse approval = approvalService.getCurrentApprovalRequest(controlId, null);
        return approval != null ? ResponseEntity.ok(approval) : ResponseEntity.noContent().build();
    }

    @GetMapping("/{controlId}/implementations/{implId}/approvals/current")
    public ResponseEntity<ApprovalResponse> getCurrentImplementationApproval(
            @PathVariable Long controlId,
            @PathVariable Long implId) {
        ApprovalResponse approval = approvalService.getCurrentApprovalRequest(null, implId);
        return approval != null ? ResponseEntity.ok(approval) : ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------------------
    // LIFECYCLE MANAGEMENT (UC-C1)
    // ---------------------------------------------------------------------
    @PatchMapping("/{id}/status")
    public ResponseEntity<ControlResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(controlService.updateStatus(id, status));
    }
}
