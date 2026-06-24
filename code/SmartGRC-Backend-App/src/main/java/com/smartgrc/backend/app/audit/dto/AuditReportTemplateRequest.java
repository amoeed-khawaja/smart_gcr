package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.ReportType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditReportTemplateRequest {
    @NotBlank
    private String name;
    
    private String description;
    
    @NotNull
    private ReportType reportType;
    
    private Boolean isDefault;
    
    private Boolean isActive;
    
    private String templateContent; // Template content/structure
    
    private String templateConfig; // JSON configuration
    
    private String fileFormat; // PDF, EXCEL, DOCX
}

