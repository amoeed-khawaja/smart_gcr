package com.smartgrc.backend.app.asset.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-S3: Link assets to risks, controls, policies, etc.
 */
@Entity
@Table(name = "asset_links")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetLink extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AssetLinkType linkType; // RISK, CONTROL, POLICY, etc.

    // Polymorphic linking - only one should be set based on linkType
    @Column(name = "linked_entity_id", nullable = false)
    private Long linkedEntityId; // ID of the linked risk/control/policy/etc.

    @Column(name = "linked_entity_code", length = 100)
    private String linkedEntityCode; // Code for quick reference

    @Column(name = "linked_entity_title", length = 255)
    private String linkedEntityTitle; // Title for display

    @Column(columnDefinition = "TEXT")
    private String notes; // How this asset relates to the linked entity

    @Column(name = "relationship_type", length = 50)
    private String relationshipType; // e.g., "AFFECTS", "MITIGATES", "REQUIRES", "CONTAINS", "PROTECTS"

    @Column(name = "is_active")
    private Boolean isActive = true;

    // UC-S3: Retain history even if asset is retired
    @Column(name = "asset_was_retired")
    private Boolean assetWasRetired = false;

    @Column(name = "asset_retirement_date")
    private java.time.LocalDate assetRetirementDate;
}

