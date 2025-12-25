package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.standard.entity.Standard;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-R2: Flexible linking of risks to assets, controls, standards, and other entities.
 */
@Entity
@Table(name = "risk_links")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskLink extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    @Enumerated(EnumType.STRING)
    @Column(name = "link_type", length = 50, nullable = false)
    private LinkType linkType; // CONTROL, STANDARD, ASSET, POLICY, etc.

    // Polymorphic linking - only one should be set based on linkType
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "control_id", nullable = true)
    private Control control;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standard_id", nullable = true)
    private Standard standard;

    // For assets - stored as string reference (can be enhanced to Asset entity later)
    @Column(length = 255)
    private String assetReference;

    // For policies or other entities - stored as string reference
    @Column(length = 255)
    private String entityReference;

    @Column(columnDefinition = "TEXT")
    private String description; // How this link relates to the risk

    @Column(length = 50)
    private String relationshipType; // e.g., "AFFECTS", "MITIGATES", "REQUIRES", "RELATED_TO"
}

