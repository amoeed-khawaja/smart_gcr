package com.smartgrc.backend.app.audit.controller;

import com.smartgrc.backend.app.audit.dto.*;
import com.smartgrc.backend.app.audit.entity.ReportType;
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

    // ----------------------------------------------------------------------
    // UC-U1: Lock Audit Results
    // ----------------------------------------------------------------------

    @PostMapping("/{id}/lock")
    public ResponseEntity<AuditResponse> lockAudit(@PathVariable Long id) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.lockAudit(id, currentUserId));
    }

    @PostMapping("/{id}/unlock")
    public ResponseEntity<AuditResponse> unlockAudit(@PathVariable Long id) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.unlockAudit(id, currentUserId));
    }

    // ----------------------------------------------------------------------
    // UC-U1: Audit Control Management
    // ----------------------------------------------------------------------

    @PostMapping("/{auditId}/controls/{controlId}")
    public ResponseEntity<Void> addControlToAudit(
            @PathVariable Long auditId,
            @PathVariable Long controlId,
            @RequestParam(required = false) String testObjective
    ) {
        auditService.addControlToAudit(auditId, controlId, testObjective);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{auditId}/controls/{controlId}")
    public ResponseEntity<Void> removeControlFromAudit(
            @PathVariable Long auditId,
            @PathVariable Long controlId
    ) {
        auditService.removeControlFromAudit(auditId, controlId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{auditId}/controls")
    public ResponseEntity<List<AuditControlResponse>> getAuditControls(@PathVariable Long auditId) {
        return ResponseEntity.ok(auditService.getAuditControls(auditId));
    }

    // ----------------------------------------------------------------------
    // UC-U2: Audit Engagement Management
    // ----------------------------------------------------------------------

    @PostMapping("/engagements")
    public ResponseEntity<EngagementResponse> createEngagement(@Valid @RequestBody EngagementRequest request) {
        Long currentUserId = 1L; // TODO: from JWT
        EngagementResponse created = auditService.createEngagement(request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/engagements/" + created.getId()))
                .body(created);
    }

    @PutMapping("/engagements/{id}")
    public ResponseEntity<EngagementResponse> updateEngagement(
            @PathVariable Long id,
            @Valid @RequestBody EngagementRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateEngagement(id, request, currentUserId));
    }

    @GetMapping("/engagements/{id}")
    public ResponseEntity<EngagementResponse> getEngagement(@PathVariable Long id) {
        return ResponseEntity.ok(auditService.getEngagement(id));
    }

    @GetMapping("/engagements")
    public ResponseEntity<List<EngagementResponse>> getAllEngagements() {
        return ResponseEntity.ok(auditService.getAllEngagements());
    }

    @DeleteMapping("/engagements/{id}")
    public ResponseEntity<Void> deleteEngagement(@PathVariable Long id) {
        auditService.deleteEngagement(id);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------------
    // UC-U3: Audit Test Management
    // ----------------------------------------------------------------------

    @PostMapping("/controls/{auditControlId}/tests")
    public ResponseEntity<AuditTestResponse> createTest(
            @PathVariable Long auditControlId,
            @Valid @RequestBody AuditTestRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        AuditTestResponse created = auditService.createTest(auditControlId, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/controls/" + auditControlId + "/tests/" + created.getId()))
                .body(created);
    }

    @PutMapping("/tests/{testId}")
    public ResponseEntity<AuditTestResponse> updateTest(
            @PathVariable Long testId,
            @Valid @RequestBody AuditTestRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateTest(testId, request, currentUserId));
    }

    @DeleteMapping("/tests/{testId}")
    public ResponseEntity<Void> deleteTest(@PathVariable Long testId) {
        auditService.deleteTest(testId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/controls/{auditControlId}/tests")
    public ResponseEntity<List<AuditTestResponse>> getTestsByAuditControl(@PathVariable Long auditControlId) {
        return ResponseEntity.ok(auditService.getTestsByAuditControl(auditControlId));
    }

    @GetMapping("/{auditId}/tests")
    public ResponseEntity<List<AuditTestResponse>> getTestsByAudit(@PathVariable Long auditId) {
        return ResponseEntity.ok(auditService.getTestsByAudit(auditId));
    }

    // ----------------------------------------------------------------------
    // UC-U4: Action Item Management
    // ----------------------------------------------------------------------

    @PostMapping("/findings/{findingId}/actions")
    public ResponseEntity<ActionItemResponse> createActionItem(
            @PathVariable Long findingId,
            @Valid @RequestBody ActionItemRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        ActionItemResponse created = auditService.createActionItem(findingId, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/findings/" + findingId + "/actions/" + created.getId()))
                .body(created);
    }

    @PutMapping("/actions/{actionId}")
    public ResponseEntity<ActionItemResponse> updateActionItem(
            @PathVariable Long actionId,
            @Valid @RequestBody ActionItemRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateActionItem(actionId, request, currentUserId));
    }

    @PutMapping("/actions/{actionId}/status")
    public ResponseEntity<ActionItemResponse> updateActionStatus(
            @PathVariable Long actionId,
            @RequestParam com.smartgrc.backend.app.audit.entity.ActionStatus status,
            @RequestParam(required = false) Integer progressPercentage,
            @RequestParam(required = false) String notes
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateActionStatus(actionId, status, progressPercentage, notes, currentUserId));
    }

    @PostMapping("/actions/{actionId}/verify")
    public ResponseEntity<ActionItemResponse> verifyActionItem(@PathVariable Long actionId) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.verifyActionItem(actionId, currentUserId));
    }

    @DeleteMapping("/actions/{actionId}")
    public ResponseEntity<Void> deleteActionItem(@PathVariable Long actionId) {
        auditService.deleteActionItem(actionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/findings/{findingId}/actions")
    public ResponseEntity<List<ActionItemResponse>> getActionItemsByFinding(@PathVariable Long findingId) {
        return ResponseEntity.ok(auditService.getActionItemsByFinding(findingId));
    }

    @GetMapping("/{auditId}/actions")
    public ResponseEntity<List<ActionItemResponse>> getActionItemsByAudit(@PathVariable Long auditId) {
        return ResponseEntity.ok(auditService.getActionItemsByAudit(auditId));
    }

    @GetMapping("/actions/overdue")
    public ResponseEntity<List<ActionItemResponse>> getOverdueActionItems() {
        return ResponseEntity.ok(auditService.getOverdueActionItems());
    }

    @GetMapping("/actions/{actionId}/status-history")
    public ResponseEntity<List<ActionStatusHistoryResponse>> getActionStatusHistory(@PathVariable Long actionId) {
        return ResponseEntity.ok(auditService.getActionStatusHistory(actionId));
    }

    // ----------------------------------------------------------------------
    // UC-U5: Audit Report Generation
    // ----------------------------------------------------------------------

    @PostMapping("/{auditId}/reports")
    public ResponseEntity<AuditReportResponse> generateReport(
            @PathVariable Long auditId,
            @Valid @RequestBody AuditReportRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        AuditReportResponse created = auditService.generateReport(auditId, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/" + auditId + "/reports/" + created.getId()))
                .body(created);
    }

    @GetMapping("/reports/{reportId}")
    public ResponseEntity<AuditReportResponse> getReport(@PathVariable Long reportId) {
        return ResponseEntity.ok(auditService.getReport(reportId));
    }

    @GetMapping("/{auditId}/reports")
    public ResponseEntity<List<AuditReportResponse>> getReportsByAudit(@PathVariable Long auditId) {
        return ResponseEntity.ok(auditService.getReportsByAudit(auditId));
    }

    @PostMapping("/reports/{reportId}/publish")
    public ResponseEntity<Void> publishReport(@PathVariable Long reportId) {
        Long currentUserId = 1L; // TODO: from JWT
        auditService.publishReport(reportId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/{reportId}/download")
    public ResponseEntity<byte[]> downloadReportArtifact(@PathVariable Long reportId) {
        byte[] content = auditService.downloadReportArtifact(reportId);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=audit-report.pdf")
                .body(content);
    }

    // ----------------------------------------------------------------------
    // UC-U1: Scope Change Approval Workflow
    // ----------------------------------------------------------------------

    @PostMapping("/{auditId}/scope-changes")
    public ResponseEntity<AuditScopeChangeResponse> requestScopeChange(
            @PathVariable Long auditId,
            @Valid @RequestBody AuditScopeChangeRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        AuditScopeChangeResponse created = auditService.requestScopeChange(auditId, request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/" + auditId + "/scope-changes/" + created.getId()))
                .body(created);
    }

    @PostMapping("/scope-changes/{scopeChangeId}/approve")
    public ResponseEntity<AuditScopeChangeResponse> approveScopeChange(
            @PathVariable Long scopeChangeId,
            @Valid @RequestBody ScopeChangeApprovalRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.approveScopeChange(scopeChangeId, request, currentUserId));
    }

    @GetMapping("/{auditId}/scope-changes")
    public ResponseEntity<List<AuditScopeChangeResponse>> getScopeChanges(@PathVariable Long auditId) {
        return ResponseEntity.ok(auditService.getScopeChanges(auditId));
    }

    @GetMapping("/scope-changes/pending")
    public ResponseEntity<List<AuditScopeChangeResponse>> getPendingScopeChanges(
            @RequestParam Long approverId
    ) {
        return ResponseEntity.ok(auditService.getPendingScopeChanges(approverId));
    }

    // ----------------------------------------------------------------------
    // UC-U1: Reopen Audit Functionality
    // ----------------------------------------------------------------------

    @PostMapping("/{id}/reopen")
    public ResponseEntity<AuditResponse> reopenAudit(
            @PathVariable Long id,
            @RequestParam String reason
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.reopenAudit(id, reason, currentUserId));
    }

    // ----------------------------------------------------------------------
    // UC-U3: Evidence Validation
    // ----------------------------------------------------------------------

    @PostMapping("/evidence/{evidenceId}/validate")
    public ResponseEntity<AuditEvidenceResponse> validateEvidence(
            @PathVariable Long evidenceId,
            @RequestParam Long fileSize,
            @RequestParam String fileType,
            @RequestParam String fileName
    ) {
        return ResponseEntity.ok(auditService.validateEvidence(evidenceId, fileSize, fileType, fileName));
    }

    // ----------------------------------------------------------------------
    // UC-U4: Automated Overdue Alerts
    // ----------------------------------------------------------------------

    @PostMapping("/actions/alerts/generate")
    public ResponseEntity<Void> generateOverdueAlerts() {
        auditService.generateOverdueAlerts();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/actions/{actionItemId}/alerts")
    public ResponseEntity<List<ActionItemAlertResponse>> getActionItemAlerts(@PathVariable Long actionItemId) {
        return ResponseEntity.ok(auditService.getActionItemAlerts(actionItemId));
    }

    @PostMapping("/alerts/{alertId}/acknowledge")
    public ResponseEntity<Void> acknowledgeAlert(@PathVariable Long alertId) {
        Long currentUserId = 1L; // TODO: from JWT
        auditService.acknowledgeAlert(alertId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/alerts/{alertId}/resolve")
    public ResponseEntity<Void> resolveAlert(
            @PathVariable Long alertId,
            @RequestParam(required = false) String resolutionNotes
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        auditService.resolveAlert(alertId, resolutionNotes, currentUserId);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------------
    // UC-U5: Report Template Customization
    // ----------------------------------------------------------------------

    @PostMapping("/report-templates")
    public ResponseEntity<AuditReportTemplateResponse> createReportTemplate(
            @Valid @RequestBody AuditReportTemplateRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        AuditReportTemplateResponse created = auditService.createReportTemplate(request, currentUserId);
        return ResponseEntity
                .created(URI.create("/api/audits/report-templates/" + created.getId()))
                .body(created);
    }

    @PutMapping("/report-templates/{templateId}")
    public ResponseEntity<AuditReportTemplateResponse> updateReportTemplate(
            @PathVariable Long templateId,
            @Valid @RequestBody AuditReportTemplateRequest request
    ) {
        Long currentUserId = 1L; // TODO: from JWT
        return ResponseEntity.ok(auditService.updateReportTemplate(templateId, request, currentUserId));
    }

    @GetMapping("/report-templates")
    public ResponseEntity<List<AuditReportTemplateResponse>> getReportTemplates(
            @RequestParam(required = false) ReportType reportType
    ) {
        if (reportType != null) {
            return ResponseEntity.ok(auditService.getReportTemplates(reportType));
        } else {
            // Return empty list if no report type specified - user must specify type
            return ResponseEntity.ok(List.of());
        }
    }

    @GetMapping("/report-templates/default")
    public ResponseEntity<AuditReportTemplateResponse> getDefaultTemplate(
            @RequestParam ReportType reportType
    ) {
        return ResponseEntity.ok(auditService.getDefaultTemplate(reportType));
    }
}
