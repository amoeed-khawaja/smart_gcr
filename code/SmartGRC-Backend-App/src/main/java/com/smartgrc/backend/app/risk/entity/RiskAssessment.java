package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * UC-R3: Stores assessment history for risks (inherent and residual).
 * Business Rule: Retain old assessments when methodology is updated.
 */
@Entity
@Table(name = "risk_assessments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessment extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    @Enumerated(EnumType.STRING)
    @Column(name = "assessment_type", length = 50, nullable = false)
    private AssessmentType assessmentType; // INHERENT or RESIDUAL

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessed_by_id")
    private User assessedBy; // Who performed the assessment

    private Integer likelihood; // 1-5
    private Integer impact; // 1-5
    private Integer score; // Calculated score
    private String rating; // Low / Medium / High / Critical

    // Heatmap position (for visualization)
    @Column(name = "heatmap_x")
    private Integer heatmapX; // X position on heatmap (typically impact)
    @Column(name = "heatmap_y")
    private Integer heatmapY; // Y position on heatmap (typically likelihood)

    // Methodology version at time of assessment (for tracking changes)
    @Column(length = 50)
    private String methodologyVersion; // e.g., "v1.0", "2024-Q1"

    @Column(columnDefinition = "TEXT")
    private String notes; // Assessment notes or justification

    // Snapshot of matrix config used (JSON or reference)
    @Column(columnDefinition = "TEXT")
    private String matrixConfigSnapshot; // Store config used for this assessment

    private Instant assessedAt; // When assessment was performed
}

