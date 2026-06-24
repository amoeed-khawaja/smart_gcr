package com.smartgrc.backend.app.importexport.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-X1: Import Job - Tracks CSV import operations
 */
@Entity(name = "ImportExportJob")
@Table(name = "import_export_jobs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportJob extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ImportType importType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ImportJobStatus status = ImportJobStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id")
    private User requestedBy;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_path", length = 500)
    private String filePath; // Server-side file path

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "total_rows")
    private Integer totalRows;

    @Column(name = "processed_rows")
    private Integer processedRows = 0;

    @Column(name = "successful_rows")
    private Integer successfulRows = 0;

    @Column(name = "failed_rows")
    private Integer failedRows = 0;

    @Column(name = "column_mapping", columnDefinition = "TEXT")
    private String columnMapping; // JSON mapping of CSV columns to entity fields

    @Column(name = "validation_rules", columnDefinition = "TEXT")
    private String validationRules; // JSON validation rules

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "result_summary", columnDefinition = "TEXT")
    private String resultSummary; // JSON summary of import results

    @Column(name = "error_file_path", length = 500)
    private String errorFilePath; // Path to CSV file with errors

    @Column(name = "allows_rollback")
    private Boolean allowsRollback = false; // Whether rollback is possible
}

