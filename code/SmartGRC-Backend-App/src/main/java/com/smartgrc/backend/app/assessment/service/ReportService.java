package com.smartgrc.backend.app.assessment.service;

import com.smartgrc.backend.app.assessment.dto.ReportGenerationRequest;
import com.smartgrc.backend.app.assessment.entity.ReportJob;

import java.util.List;

/**
 * UC-M5: Service for generating compliance reports.
 */
public interface ReportService {
    ReportJob generateReport(ReportGenerationRequest request, Long currentUserId);
    ReportJob getReportJob(Long jobId);
    List<ReportJob> getReportJobsByUser(Long userId);
    byte[] downloadReportArtifact(Long jobId);
}

