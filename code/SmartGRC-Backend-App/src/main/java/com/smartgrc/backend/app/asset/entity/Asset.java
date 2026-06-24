package com.smartgrc.backend.app.asset.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-S1: Asset Register - Applications, databases, servers, processes
 */
@Entity
@Table(name = "assets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Asset extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String code; // e.g., "AST-001"

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AssetType type; // APPLICATION, DATABASE, SERVER, etc.

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AssetStatus status = AssetStatus.ACTIVE;

    // UC-S1: Classification (mandatory)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classification_id", nullable = false)
    private AssetClassification classification;

    // UC-S1: Owner (required)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    // Business Unit linkage
    @Column(name = "business_unit", length = 255)
    private String businessUnit;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "vendor", length = 255)
    private String vendor;

    @Column(name = "version", length = 100)
    private String version;

    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(name = "hostname", length = 255)
    private String hostname;

    @Column(name = "operating_system", length = 255)
    private String operatingSystem;

    @Column(name = "acquisition_date")
    private LocalDate acquisitionDate;

    @Column(name = "retirement_date")
    private LocalDate retirementDate;

    @Column(name = "last_updated_date")
    private LocalDate lastUpdatedDate;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Column(name = "criticality", length = 50)
    private String criticality; // Low, Medium, High, Critical

    @Column(name = "confidentiality_level", length = 50)
    private String confidentialityLevel;

    @Column(name = "integrity_level", length = 50)
    private String integrityLevel;

    @Column(name = "availability_level", length = 50)
    private String availabilityLevel;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_retired")
    private Boolean isRetired = false;

    // UC-S3: Links to risks, controls, policies (via AssetLink)
    @OneToMany(mappedBy = "asset", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AssetLink> links = new ArrayList<>();
}

