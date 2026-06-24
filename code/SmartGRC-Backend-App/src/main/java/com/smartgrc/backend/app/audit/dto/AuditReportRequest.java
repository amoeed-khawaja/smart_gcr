package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.ReportType;
import com.smartgrc.backend.app.assessment.entity.FileFormat;
import lombok.Data;

/**
 * UC-U5: Request for generating audit report.
 */
@Data
public class AuditReportRequest {
    private String name;
    private ReportType reportType; // SUMMARY, DETAILED, EXECUTIVE
    private FileFormat fileFormat; // PDF, EXCEL
}

