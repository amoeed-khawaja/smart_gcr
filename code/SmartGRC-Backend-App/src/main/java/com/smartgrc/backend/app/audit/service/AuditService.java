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
}
