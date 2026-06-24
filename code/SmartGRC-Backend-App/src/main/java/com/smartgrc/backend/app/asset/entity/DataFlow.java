package com.smartgrc.backend.app.asset.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-S2: Data Flow - Source, destination, purpose, legal basis, processors
 */
@Entity
@Table(name = "data_flows")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataFlow extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String code; // e.g., "DF-001"

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT", name = "purpose")
    private String purpose; // Purpose of data processing

    @Column(columnDefinition = "TEXT", name = "legal_basis")
    private String legalBasis; // GDPR legal basis (consent, contract, legal obligation, etc.)

    @Column(name = "data_categories", columnDefinition = "TEXT")
    private String dataCategories; // Types of data (personal, financial, health, etc.)

    @Column(name = "retention_period_days")
    private Integer retentionPeriodDays;

    @Column(name = "requires_review")
    private Boolean requiresReview = false;

    @Column(name = "last_review_date")
    private LocalDate lastReviewDate;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Column(name = "status", length = 50)
    private String status = "ACTIVE"; // ACTIVE, INACTIVE, UNDER_REVIEW

    // Process Owner
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "process_owner_id")
    private User processOwner;

    // UC-S2: Data flow nodes (source, destination, intermediate)
    @OneToMany(mappedBy = "dataFlow", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DataFlowNode> nodes = new ArrayList<>();

    // UC-S2: Processors (third parties processing the data)
    @OneToMany(mappedBy = "dataFlow", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Processor> processors = new ArrayList<>();
}

