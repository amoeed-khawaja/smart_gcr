package com.smartgrc.backend.app.audit.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-U5: Generated audit report artifact (PDF/Excel file).
 */
@Entity
@Table(name = "audit_report_artifacts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditReportArtifact extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audit_report_id", nullable = false, unique = true)
    private AuditReport auditReport;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_format", length = 20, nullable = false)
    private com.smartgrc.backend.app.assessment.entity.FileFormat fileFormat; // PDF, EXCEL

    @Column(nullable = false, length = 500)
    private String filePath; // Path to stored file

    @Column(nullable = false, length = 200)
    private String fileName; // Original file name

    @Column(name = "file_size")
    private Long fileSize; // File size in bytes

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt; // When file was generated

    @Column(length = 50)
    private String mimeType; // MIME type (e.g., "application/pdf")
}

