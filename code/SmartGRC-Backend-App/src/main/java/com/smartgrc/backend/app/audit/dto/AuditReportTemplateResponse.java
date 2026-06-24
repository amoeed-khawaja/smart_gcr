package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.ReportType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AuditReportTemplateResponse {
    private Long id;
    private String name;
    private String description;
    private ReportType reportType;
    private Boolean isDefault;
    private Boolean isActive;
    private String templateContent;
    private String templateConfig;
    private String fileFormat;
    private Instant createdAt;
    private Instant updatedAt;
}

