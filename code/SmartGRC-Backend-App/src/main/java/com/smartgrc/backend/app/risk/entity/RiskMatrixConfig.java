package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-R3: Configurable risk matrix/scales for calculating risk scores and ratings.
 * Business Rule: Scales and matrix centrally configurable.
 */
@Entity
@Table(name = "risk_matrix_configs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskMatrixConfig extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name; // e.g., "Default 5x5 Matrix", "ISO 27005 Matrix"

    @Column(length = 50)
    private String version; // e.g., "v1.0", "2024-Q1"

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true; // Only one active config at a time

    // Scale configuration
    @Column(name = "likelihood_scale_min")
    @Builder.Default
    private Integer likelihoodScaleMin = 1; // Default 1-5
    @Column(name = "likelihood_scale_max")
    @Builder.Default
    private Integer likelihoodScaleMax = 5;

    @Column(name = "impact_scale_min")
    @Builder.Default
    private Integer impactScaleMin = 1; // Default 1-5
    @Column(name = "impact_scale_max")
    @Builder.Default
    private Integer impactScaleMax = 5;

    // Rating thresholds (score ranges)
    @Column(name = "critical_threshold_min")
    @Builder.Default
    private Integer criticalThresholdMin = 20; // Score >= 20 = Critical
    @Column(name = "high_threshold_min")
    @Builder.Default
    private Integer highThresholdMin = 12; // Score >= 12 = High
    @Column(name = "medium_threshold_min")
    @Builder.Default
    private Integer mediumThresholdMin = 6; // Score >= 6 = Medium
    // Below medium = Low

    // Matrix configuration (JSON format for flexibility)
    @Column(columnDefinition = "TEXT")
    private String matrixDefinition; // JSON: { "1": {"1": "Low", "2": "Low", ...}, ... }

    @Column(columnDefinition = "TEXT")
    private String description; // Description of this matrix configuration
}

