package com.smartgrc.backend.app.audit.controller;

import com.smartgrc.backend.app.audit.dto.*;
import com.smartgrc.backend.app.audit.service.AuditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/audits")
@RequiredArgsConstructor
@CrossOrigin
public class AuditController {

    private final AuditService auditService;

    // ---------- AUDITS ----------

    @PostMapping
    public ResponseEntity<AuditResponse> createAudit(@Valid @RequestBody AuditRequest request) {
        Long currentUserId = 1L; // TODO: get from JWT
        AuditResponse created = auditService.createAudit(request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AuditResponse> updateAudit(
            @PathVariable Long id,
            @Valid @RequestBody AuditRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateAudit(id, request, currentUserId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditResponse> getAudit(@PathVariable Long id) {
        return ResponseEntity.ok(auditService.getAudit(id));
    }

    @GetMapping
    public ResponseEntity<List<AuditResponse>> getAllAudits() {
        return ResponseEntity.ok(auditService.getAllAudits());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAudit(@PathVariable Long id) {
        auditService.deleteAudit(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- FINDINGS ----------

    @GetMapping("/{auditId}/findings")
    public ResponseEntity<List<AuditFindingResponse>> getFindings(@PathVariable Long auditId) {
        return ResponseEntity.ok(auditService.getFindings(auditId));
    }

    @PostMapping("/{auditId}/findings")
    public ResponseEntity<AuditFindingResponse> addFinding(
            @PathVariable Long auditId,
            @Valid @RequestBody AuditFindingRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        AuditFindingResponse created = auditService.addFinding(auditId, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/" + auditId + "/findings/" + created.getId()))
                .body(created);
    }

    @PutMapping("/{auditId}/findings/{findingId}")
    public ResponseEntity<AuditFindingResponse> updateFinding(
            @PathVariable Long auditId,
            @PathVariable Long findingId,
            @Valid @RequestBody AuditFindingRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateFinding(auditId, findingId, request, currentUserId));
    }

    @DeleteMapping("/{auditId}/findings/{findingId}")
    public ResponseEntity<Void> deleteFinding(
            @PathVariable Long auditId,
            @PathVariable Long findingId
    ) {
        auditService.deleteFinding(auditId, findingId);
        return ResponseEntity.noContent().build();
    }

    // ---------- EVIDENCE ----------

    @GetMapping("/findings/{findingId}/evidence")
    public ResponseEntity<List<AuditEvidenceResponse>> getEvidence(@PathVariable Long findingId) {
        return ResponseEntity.ok(auditService.getEvidence(findingId));
    }

    @PostMapping("/findings/{findingId}/evidence")
    public ResponseEntity<AuditEvidenceResponse> addEvidence(
            @PathVariable Long findingId,
            @Valid @RequestBody AuditEvidenceRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        AuditEvidenceResponse created = auditService.addEvidence(findingId, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/findings/" + findingId + "/evidence/" + created.getId()))
                .body(created);
    }

    @PutMapping("/findings/{findingId}/evidence/{evidenceId}")
    public ResponseEntity<AuditEvidenceResponse> updateEvidence(
            @PathVariable Long findingId,
            @PathVariable Long evidenceId,
            @Valid @RequestBody AuditEvidenceRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateEvidence(findingId, evidenceId, request, currentUserId));
    }

    @DeleteMapping("/findings/{findingId}/evidence/{evidenceId}")
    public ResponseEntity<Void> deleteEvidence(
            @PathVariable Long findingId,
            @PathVariable Long evidenceId
    ) {
        auditService.deleteEvidence(findingId, evidenceId);
        return ResponseEntity.noContent().build();
    }

    // ---------- SUMMARY / FILTER ENDPOINTS ----------

    /**
     * Returns count of open MAJOR NCs grouped by clauseRef.
     */
    @GetMapping("/findings/summary/major-open-by-clause")
    public ResponseEntity<List<MajorNcClauseSummaryDTO>> getMajorOpenNcByClause() {
        return ResponseEntity.ok(auditService.getMajorOpenNcByClause());
    }

    /**
     * Returns count of open MAJOR NCs grouped by Program (GRC program via control mappings).
     */
    @GetMapping("/findings/summary/major-open-by-program")
    public ResponseEntity<List<MajorNcProgramSummaryDTO>> getMajorOpenNcByProgram() {
        return ResponseEntity.ok(auditService.getMajorOpenNcByProgram());
    }
}
