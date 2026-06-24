package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "risks")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class Risk extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Basic info ---
    @Column(nullable = false, unique = true)
    private String code;       // RISK-001, etc.

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // UC-R1: Enhanced risk details
    @Column(columnDefinition = "TEXT")
    private String scenario; // Risk scenario description

    @Column(columnDefinition = "TEXT")
    private String cause; // Root cause

    @Column(columnDefinition = "TEXT")
    private String consequence; // Potential consequences

    @Column(length = 500)
    private String relatedAssets; // Related assets/systems (comma-separated or JSON)

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "category_id", nullable = true)
    private RiskCategory category;
// Operational, Strategic, Compliance...

    @Enumerated(EnumType.STRING)
    private RiskType type; // Threat / Vulnerability / Process / People / Technology

    // --- Assessment scoring ---
    private Integer likelihood;   // 1–5
    private Integer impact;       // 1–5

    private Integer inherentScore;   // likelihood * impact
    private Integer residualScore;   // after controls applied
    private String inherentRating;   // Low / Medium / High / Critical
    private String residualRating;

    // --- Ownership (UC-R2: Mandatory) ---
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner; // UC-R2: Mandatory ownership

    @ManyToOne(fetch = FetchType.LAZY)
    private User reviewer;

    // --- Control linkage (legacy - kept for backward compatibility) ---
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "risk_controls",
            joinColumns = @JoinColumn(name = "risk_id"),
            inverseJoinColumns = @JoinColumn(name = "control_id")
    )
    private List<Control> relatedControls;

    // UC-R1: Mitigations (controls/implementations as mitigations)
    @OneToMany(mappedBy = "risk", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<RiskMitigation> mitigations = new ArrayList<>();

    // --- Treatment plan ---
    @Enumerated(EnumType.STRING)
    @Column(name = "treatment_type", length = 50)
    private TreatmentType treatmentType; // UC-R1: ACCEPT, MITIGATE, TRANSFER, AVOID

    private String treatmentPlan;  // e.g. MFA rollout, firewall upgrade

    private LocalDate treatmentDueDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private RiskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TreatmentStatus treatmentStatus;

    // UC-R1: Review & monitoring
    private LocalDate nextReviewDate;
    private Integer reviewFrequencyMonths; // Auto-calculated based on rating

    // UC-R1: Risk appetite threshold (configurable, default 12 = High)
    private Integer riskAppetiteThreshold = 12; // Risks above this require approval to ACCEPT

    // UC-R2: Close/Archive functionality
    @Column(columnDefinition = "TEXT")
    private String closeRationale; // Rationale when closing a risk

    @Column(name = "is_archived")
    private Boolean isArchived = false; // Archive flag

    private LocalDate archivedDate; // When risk was archived

    // UC-R2: RiskLinks for flexible linking to assets/controls/standards
    @OneToMany(mappedBy = "risk", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<RiskLink> links = new ArrayList<>();

    // --- Audit Logs will attach separately ---

    public void computeInherentScore() {
        if (likelihood != null && impact != null) {
            this.inherentScore = likelihood * impact;
            this.inherentRating = computeRating(inherentScore);
        }
    }

    private String computeRating(int score) {
        if (score >= 20) return "Critical";
        if (score >= 12) return "High";
        if (score >= 6)  return "Medium";
        return "Low";
    }

    /**
     * UC-R1: Compute residual score considering mitigations (controls/implementations).
     * Business Rule: If no mitigations exist, residual equals inherent (requires justification).
     */
    public void computeResidualScore() {
        // Use mitigations if available, otherwise fall back to relatedControls
        if (mitigations != null && !mitigations.isEmpty()) {
            // Calculate average effectiveness from mitigations
            double totalEffectiveness = mitigations.stream()
                    .mapToInt(m -> {
                        if (m.getControl() != null && m.getControl().getEffectivenessScore() != null) {
                            return m.getControl().getEffectivenessScore();
                        } else if (m.getImplementation() != null && m.getImplementation().getStatus() != null) {
                            // UC-R4: Implementation effectiveness based on status
                            // Business Rule: Planned mitigation reduces effectiveness only partially (configurable)
                            // Effectiveness percentages: IN_PLACE=80%, IN_PROGRESS=50%, PLANNED=20%, RETIRED=0%
                            String status = m.getImplementation().getStatus().name();
                            if ("IN_PLACE".equals(status)) return 80;
                            if ("IN_PROGRESS".equals(status)) return 50;
                            if ("PLANNED".equals(status)) return 20; // UC-R4: Partial effectiveness for planned
                            if ("RETIRED".equals(status)) return 0; // UC-R4: Retired implementations have no effectiveness
                            return 0;
                        } else if (m.getEffectiveness() != null) {
                            return m.getEffectiveness();
                        }
                        return 0;
                    })
                    .sum();

            double avgEffectiveness = totalEffectiveness / mitigations.size();
            int reduction = (int) ((avgEffectiveness * inherentScore) / 100.0);
            this.residualScore = Math.max(1, inherentScore - reduction);
            this.residualRating = computeRating(residualScore);
        } else if (relatedControls != null && !relatedControls.isEmpty()) {
            // Fallback to legacy relatedControls
            int avgEffectiveness = (int) relatedControls.stream()
                    .mapToInt(Control::getEffectivenessScore)
                    .average()
                    .orElse(0);

            int reduction = (avgEffectiveness * inherentScore) / 100;
            this.residualScore = Math.max(1, inherentScore - reduction);
            this.residualRating = computeRating(residualScore);
        } else {
            // No mitigations - residual equals inherent (requires justification per UC-R1)
            this.residualScore = inherentScore;
            this.residualRating = inherentRating;
        }
    }

    /**
     * UC-R1: Calculate review frequency based on risk rating.
     * Business Rule: Review frequency depends on rating.
     */
    public void calculateReviewFrequency() {
        if (residualRating != null) {
            String rating = residualRating.toUpperCase();
            if ("CRITICAL".equals(rating)) {
                this.reviewFrequencyMonths = 1; // Monthly for critical
            } else if ("HIGH".equals(rating)) {
                this.reviewFrequencyMonths = 3; // Quarterly for high
            } else if ("MEDIUM".equals(rating)) {
                this.reviewFrequencyMonths = 6; // Semi-annually for medium
            } else {
                this.reviewFrequencyMonths = 12; // Annually for low
            }
        } else if (inherentRating != null) {
            // Use inherent if residual not set
            String rating = inherentRating.toUpperCase();
            if ("CRITICAL".equals(rating)) {
                this.reviewFrequencyMonths = 1;
            } else if ("HIGH".equals(rating)) {
                this.reviewFrequencyMonths = 3;
            } else if ("MEDIUM".equals(rating)) {
                this.reviewFrequencyMonths = 6;
            } else {
                this.reviewFrequencyMonths = 12;
            }
        } else {
            this.reviewFrequencyMonths = 12; // Default annual
        }
    }

    /**
     * UC-R1: Check if risk exceeds appetite threshold.
     */
    public boolean exceedsAppetite() {
        return residualScore != null && residualScore > riskAppetiteThreshold;
    }

}

