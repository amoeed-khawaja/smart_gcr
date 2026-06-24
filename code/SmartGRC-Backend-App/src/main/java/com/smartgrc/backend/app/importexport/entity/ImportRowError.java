package com.smartgrc.backend.app.importexport.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-X1: Import Row Error - Tracks errors for specific rows in import
 */
@Entity
@Table(name = "import_row_errors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportRowError extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "import_job_id", nullable = false)
    private ImportJob importJob;

    @Column(name = "row_num", nullable = false)
    private Integer rowNumber; // Row number in CSV (1-based)

    @Column(name = "row_data", columnDefinition = "TEXT")
    private String rowData; // The actual row data (JSON or CSV)

    @Column(name = "error_type", length = 100)
    private String errorType; // e.g., "VALIDATION_ERROR", "DUPLICATE", "FOREIGN_KEY_ERROR"

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "field_name", length = 255)
    private String fieldName; // Which field caused the error

    @Column(name = "field_value", length = 500)
    private String fieldValue; // The problematic value
}

