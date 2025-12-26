package com.smartgrc.backend.app.standard.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "import_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportJob extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ImportType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    @Builder.Default
    private ImportStatus status = ImportStatus.PENDING;

    @Column(nullable = false)
    private Long requestedBy;

    @Column(length = 500)
    private String fileName;

    @Column(length = 1000)
    private String description;

    @Column(columnDefinition = "TEXT")
    private String resultJson;

    @Column(length = 500)
    private String errorFilePath;

    @Column
    private Integer totalRows;

    @Column
    private Integer successfulRows;

    @Column
    private Integer failedRows;

    @Column
    private Boolean dryRun;

    @OneToMany(mappedBy = "importJob", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ImportRow> rows = new ArrayList<>();

    public enum ImportType {
        STANDARDS,
        CONTROLS,
        ASSETS
    }

    public enum ImportStatus {
        PENDING,
        VALIDATING,
        VALIDATED,
        PROCESSING,
        COMPLETED,
        FAILED,
        CANCELLED
    }
}

