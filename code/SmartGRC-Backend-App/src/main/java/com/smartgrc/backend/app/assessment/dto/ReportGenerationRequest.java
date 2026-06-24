package com.smartgrc.backend.app.assessment.dto;

import com.smartgrc.backend.app.assessment.entity.FileFormat;
import com.smartgrc.backend.app.assessment.entity.ReportType;
import lombok.Data;

/**
 * UC-M5: Request for generating compliance report.
 */
@Data
public class ReportGenerationRequest {
    private String name; // Report name
    private ReportType reportType;
    private Long programId; // Filter by program (optional)
    private Long standardId; // Filter by standard (optional)
    private FileFormat fileFormat; // PDF or EXCEL
}

