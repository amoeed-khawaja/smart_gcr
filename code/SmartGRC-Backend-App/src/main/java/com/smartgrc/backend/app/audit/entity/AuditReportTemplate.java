package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-U5: Customizable report templates for audit reports.
 */
@Entity
@Table(name = "audit_report_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditReportTemplate extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name; // Template name

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", length = 50, nullable = false)
    private ReportType reportType; // SUMMARY, DETAILED, EXECUTIVE

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false; // Whether this is the default template for the report type

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true; // Whether template is active

    // Template content - can be HTML, Markdown, or structured JSON
    @Column(columnDefinition = "TEXT")
    private String templateContent; // Template content/structure

    // Template configuration (JSON)
    @Column(columnDefinition = "TEXT")
    private String templateConfig; // JSON configuration for sections, fields, etc.

    @Column(name = "file_format", length = 50)
    private String fileFormat; // PDF, EXCEL, DOCX
}

