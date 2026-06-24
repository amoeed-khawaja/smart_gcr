package com.smartgrc.backend.app.assessment.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-M5: Generated report artifact (PDF/Excel file).
 */
@Entity
@Table(name = "report_artifacts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportArtifact extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_job_id", nullable = false, unique = true)
    private ReportJob reportJob;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_format", length = 20, nullable = false)
    private FileFormat fileFormat; // PDF, EXCEL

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

