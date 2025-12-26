package com.smartgrc.backend.app.standard.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "import_rows")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportRow extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_job_id", nullable = false)
    private ImportJob importJob;

    @Column(nullable = false)
    private Integer rowNumber;

    @Column(columnDefinition = "TEXT")
    private String rawData;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private RowStatus status;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Column
    private Long createdEntityId; // ID of created Standard/Requirement/Control

    @Column(length = 100)
    private String createdEntityType; // "Standard", "Requirement", "Control"

    public enum RowStatus {
        PENDING,
        VALID,
        INVALID,
        PROCESSED,
        FAILED,
        SKIPPED
    }
}

