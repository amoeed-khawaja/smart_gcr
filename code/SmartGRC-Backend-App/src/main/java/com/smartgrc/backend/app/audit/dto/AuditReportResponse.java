package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.ReportStatus;
import com.smartgrc.backend.app.audit.entity.ReportType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-U5: Response for audit report.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditReportResponse {
    private Long id;
    private Long auditId;
    private String auditCode;
    private String auditTitle;

    private String name;
    private ReportType reportType; // SUMMARY, DETAILED, EXECUTIVE
    private ReportStatus status; // DRAFT, PUBLISHED

    private String summary;

    private Long generatedById;
    private String generatedByUsername;
    private Instant generatedAt;

    private Long publishedById;
    private String publishedByUsername;
    private Instant publishedAt;

    // UC-U5: Report artifact
    private Long artifactId;
    private String artifactFileName;
    private String artifactFilePath;
    private Long artifactFileSize;
    private String artifactMimeType;

    private Instant createdAt;
    private Instant updatedAt;
}

