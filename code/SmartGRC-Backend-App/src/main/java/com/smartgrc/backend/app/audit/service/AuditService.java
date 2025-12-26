package com.smartgrc.backend.app.audit.service;

import com.smartgrc.backend.app.audit.dto.*;

import java.util.List;

public interface AuditService {

    // ----- AUDITS -----

    AuditResponse createAudit(AuditRequest request, Long currentUserId);

    AuditResponse updateAudit(Long id, AuditRequest request, Long currentUserId);

    AuditResponse getAudit(Long id);

    List<AuditResponse> getAllAudits();

    void deleteAudit(Long id);

    // ----- FINDINGS -----

    AuditFindingResponse addFinding(Long auditId, AuditFindingRequest request, Long currentUserId);

    AuditFindingResponse updateFinding(Long auditId, Long findingId, AuditFindingRequest request, Long currentUserId);

    void deleteFinding(Long auditId, Long findingId);

    List<AuditFindingResponse> getFindings(Long auditId);

    // ----- EVIDENCE -----

    AuditEvidenceResponse addEvidence(Long findingId, AuditEvidenceRequest request, Long currentUserId);

    AuditEvidenceResponse updateEvidence(Long findingId, Long evidenceId, AuditEvidenceRequest request, Long currentUserId);

    void deleteEvidence(Long findingId, Long evidenceId);

    List<AuditEvidenceResponse> getEvidence(Long findingId);

    // ----- SUMMARY / FILTERS -----

    /**
     * Group open MAJOR nonconformities by clause reference (e.g. A.9.2.3).
     */
    List<MajorNcClauseSummaryDTO> getMajorOpenNcByClause();

    /**
     * Group open MAJOR nonconformities by GRC Program (via Control -> ControlStandardMapping -> Program).
     */
    List<MajorNcProgramSummaryDTO> getMajorOpenNcByProgram();

    // ----------------------------------------------------------------------
    // UC-U2: Audit Engagement Management
    // ----------------------------------------------------------------------
    EngagementResponse createEngagement(EngagementRequest request, Long currentUserId);
    EngagementResponse updateEngagement(Long id, EngagementRequest request, Long currentUserId);
    EngagementResponse getEngagement(Long id);
    List<EngagementResponse> getAllEngagements();
    void deleteEngagement(Long id);

    // ----------------------------------------------------------------------
    // UC-U1: Audit Control Management
    // ----------------------------------------------------------------------
    void addControlToAudit(Long auditId, Long controlId, String testObjective);
    void removeControlFromAudit(Long auditId, Long controlId);
    List<com.smartgrc.backend.app.audit.dto.AuditControlResponse> getAuditControls(Long auditId);

    // ----------------------------------------------------------------------
    // UC-U3: Audit Test Management
    // ----------------------------------------------------------------------
    AuditTestResponse createTest(Long auditControlId, AuditTestRequest request, Long currentUserId);
    AuditTestResponse updateTest(Long testId, AuditTestRequest request, Long currentUserId);
    void deleteTest(Long testId);
    List<AuditTestResponse> getTestsByAuditControl(Long auditControlId);
    List<AuditTestResponse> getTestsByAudit(Long auditId);

    // ----------------------------------------------------------------------
    // UC-U1: Lock Audit Results
    // ----------------------------------------------------------------------
    AuditResponse lockAudit(Long auditId, Long currentUserId);
    AuditResponse unlockAudit(Long auditId, Long currentUserId);

    // ----------------------------------------------------------------------
    // UC-U4: Action Item Management
    // ----------------------------------------------------------------------
    ActionItemResponse createActionItem(Long findingId, ActionItemRequest request, Long currentUserId);
    ActionItemResponse updateActionItem(Long actionId, ActionItemRequest request, Long currentUserId);
    ActionItemResponse updateActionStatus(Long actionId, com.smartgrc.backend.app.audit.entity.ActionStatus status, Integer progressPercentage, String notes, Long currentUserId);
    ActionItemResponse verifyActionItem(Long actionId, Long currentUserId);
    void deleteActionItem(Long actionId);
    List<ActionItemResponse> getActionItemsByFinding(Long findingId);
    List<ActionItemResponse> getActionItemsByAudit(Long auditId);
    List<ActionItemResponse> getOverdueActionItems();
    List<com.smartgrc.backend.app.audit.dto.ActionStatusHistoryResponse> getActionStatusHistory(Long actionId);

    // ----------------------------------------------------------------------
    // UC-U5: Audit Report Generation
    // ----------------------------------------------------------------------
    AuditReportResponse generateReport(Long auditId, AuditReportRequest request, Long currentUserId);
    AuditReportResponse getReport(Long reportId);
    List<AuditReportResponse> getReportsByAudit(Long auditId);
    void publishReport(Long reportId, Long currentUserId);
    byte[] downloadReportArtifact(Long reportId);

    // ----------------------------------------------------------------------
    // UC-U1: Scope Change Approval Workflow
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.audit.dto.AuditScopeChangeResponse requestScopeChange(Long auditId, com.smartgrc.backend.app.audit.dto.AuditScopeChangeRequest request, Long currentUserId);
    com.smartgrc.backend.app.audit.dto.AuditScopeChangeResponse approveScopeChange(Long scopeChangeId, com.smartgrc.backend.app.audit.dto.ScopeChangeApprovalRequest request, Long currentUserId);
    List<com.smartgrc.backend.app.audit.dto.AuditScopeChangeResponse> getScopeChanges(Long auditId);
    List<com.smartgrc.backend.app.audit.dto.AuditScopeChangeResponse> getPendingScopeChanges(Long approverId);

    // ----------------------------------------------------------------------
    // UC-U1: Reopen Audit Functionality
    // ----------------------------------------------------------------------
    AuditResponse reopenAudit(Long auditId, String reason, Long currentUserId);

    // ----------------------------------------------------------------------
    // UC-U3: Evidence Validation
    // ----------------------------------------------------------------------
    AuditEvidenceResponse validateEvidence(Long evidenceId, Long fileSize, String fileType, String fileName);

    // ----------------------------------------------------------------------
    // UC-U4: Automated Overdue Alerts
    // ----------------------------------------------------------------------
    void generateOverdueAlerts();
    List<com.smartgrc.backend.app.audit.dto.ActionItemAlertResponse> getActionItemAlerts(Long actionItemId);
    void acknowledgeAlert(Long alertId, Long currentUserId);
    void resolveAlert(Long alertId, String resolutionNotes, Long currentUserId);

    // ----------------------------------------------------------------------
    // UC-U5: Report Template Customization
    // ----------------------------------------------------------------------
    com.smartgrc.backend.app.audit.dto.AuditReportTemplateResponse createReportTemplate(com.smartgrc.backend.app.audit.dto.AuditReportTemplateRequest request, Long currentUserId);
    com.smartgrc.backend.app.audit.dto.AuditReportTemplateResponse updateReportTemplate(Long templateId, com.smartgrc.backend.app.audit.dto.AuditReportTemplateRequest request, Long currentUserId);
    List<com.smartgrc.backend.app.audit.dto.AuditReportTemplateResponse> getReportTemplates(com.smartgrc.backend.app.audit.entity.ReportType reportType);
    com.smartgrc.backend.app.audit.dto.AuditReportTemplateResponse getDefaultTemplate(com.smartgrc.backend.app.audit.entity.ReportType reportType);
}
