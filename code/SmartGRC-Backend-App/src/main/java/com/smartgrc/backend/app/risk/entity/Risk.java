package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseEntity;
import com.smartgrc.backend.app.control.entity.Control;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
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

    // --- Ownership ---
    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    private User reviewer;

    // --- Control linkage ---
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "risk_controls",
            joinColumns = @JoinColumn(name = "risk_id"),
            inverseJoinColumns = @JoinColumn(name = "control_id")
    )
    private List<Control> relatedControls;

    // --- Treatment plan ---
    private String treatmentPlan;  // e.g. MFA rollout, firewall upgrade

    private LocalDate treatmentDueDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private RiskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TreatmentStatus treatmentStatus;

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

    public void computeResidualScore() {
        if (relatedControls != null && !relatedControls.isEmpty()) {

            int avgEffectiveness = (int) relatedControls.stream()
                    .mapToInt(Control::getEffectivenessScore)
                    .average()
                    .orElse(0);

            int reduction = (avgEffectiveness * inherentScore) / 100;

            this.residualScore = Math.max(1, inherentScore - reduction);
            this.residualRating = computeRating(residualScore);
        } else {
            this.residualScore = inherentScore;
            this.residualRating = inherentRating;
        }
    }

}

