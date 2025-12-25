package com.smartgrc.backend.app.control.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.control.entity.ControlEnums.*;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

import static com.smartgrc.backend.app.control.entity.ControlEnums.ControlType.PHYSICAL;
import static com.smartgrc.backend.app.incident.entity.IncidentType.OPERATIONAL;
import static com.smartgrc.backend.app.standard.entity.StandardType.POLICY;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Control extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private EnforcementCategory enforcement;

    @Enumerated(EnumType.STRING)
    private ControlStatus status;

    // UC-C4: Workflow status for approval process
    @Enumerated(EnumType.STRING)
    @Column(name = "workflow_status", length = 50)
    private ControlEnums.ControlWorkflowStatus workflowStatus = ControlEnums.ControlWorkflowStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    private ControlFrequency frequency;

    @Enumerated(EnumType.STRING)
    @Column(name = "control_type", length = 30)
    private ControlType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "control_category", length = 50)
    private ControlCategory category;

    // maturity / strength of control
    @Column(name = "effectiveness_score")
    private Integer effectivenessScore; // 1–100

    // whether control is automated
    private Boolean automated;

    // cost rating (1–5)
    private Integer costRating;

    // ease of implementation (1–5)
    private Integer implementationDifficulty;



    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    // ---------------- ORIGINAL RELATIONSHIPS USED BY SEEDER ----------------

    @OneToMany(mappedBy = "control", cascade = CascadeType.ALL)
    private Set<ControlStandardMapping> mappings = new HashSet<>();

    @OneToMany(mappedBy = "control", cascade = CascadeType.ALL)
    private Set<ControlImplementation> implementations = new HashSet<>();


    // ---------------- ADDED FOR GRC RELATIONSHIPS ----------------

    @ManyToMany
    @JoinTable(
            name = "risk_controls",
            joinColumns = @JoinColumn(name = "control_id"),
            inverseJoinColumns = @JoinColumn(name = "risk_id")
    )
    private Set<Risk> risks = new HashSet<>();


    @ManyToMany
    @JoinTable(
            name = "control_compliance_requirements",
            joinColumns = @JoinColumn(name = "control_id"),
            inverseJoinColumns = @JoinColumn(name = "compliance_req_id")
    )
    private Set<ComplianceRequirement> complianceRequirements = new HashSet<>();

    /**
     * Computes effectiveness score based on control status, frequency, and implementation status (UC-C2).
     * Business Rule: Implementation status affects effectiveness (planned ≠ fully effective).
     */
    public void computeEffectiveness() {
        if (this.frequency == null || this.status == null) {
            this.effectivenessScore = null;
            return;
        }
        int base;
        switch (this.frequency) {
            case CONTINUOUS:
                base = 100;
                break;
            case DAILY:
                base = 90;
                break;
            case WEEKLY:
                base = 80;
                break;
            case MONTHLY:
                base = 70;
                break;
            case QUARTERLY:
                base = 60;
                break;
            case ANNUAL:
                base = 50;
                break;
            case ON_DEMAND:
            default:
                base = 40;
                break;
        }
        switch (this.status) {
            case ACTIVE:
                break;
            case DRAFT:
                base -= 10;
                break;
            case DEPRECATED:
                base -= 20;
                break;
            default:
                break;
        }

        // UC-C2: Implementation status affects effectiveness
        if (this.implementations != null && !this.implementations.isEmpty()) {
            long inPlaceCount = this.implementations.stream()
                    .filter(impl -> impl.getStatus() != null && 
                            impl.getStatus().name().equals("IN_PLACE"))
                    .count();
            long plannedCount = this.implementations.stream()
                    .filter(impl -> impl.getStatus() != null && 
                            impl.getStatus().name().equals("PLANNED"))
                    .count();
            long inProgressCount = this.implementations.stream()
                    .filter(impl -> impl.getStatus() != null && 
                            impl.getStatus().name().equals("IN_PROGRESS"))
                    .count();
            long retiredCount = this.implementations.stream()
                    .filter(impl -> impl.getStatus() != null && 
                            impl.getStatus().name().equals("RETIRED"))
                    .count();
            
            int totalImpls = this.implementations.size();
            
            // If all implementations are IN_PLACE, boost effectiveness
            if (inPlaceCount == totalImpls && totalImpls > 0) {
                base += 5; // Small boost for fully implemented
            }
            // If there are PLANNED implementations, reduce effectiveness (not fully effective)
            else if (plannedCount > 0) {
                base -= (int) (plannedCount * 10.0 / totalImpls); // Reduce by 10 points per planned implementation
            }
            // If there are IN_PROGRESS implementations, slight reduction
            else if (inProgressCount > 0 && inPlaceCount == 0) {
                base -= (int) (inProgressCount * 5.0 / totalImpls); // Reduce by 5 points per in-progress
            }
            // If all implementations are RETIRED, significant reduction
            if (retiredCount == totalImpls && totalImpls > 0) {
                base -= 15;
            }
        } else {
            // No implementations = control is not actually implemented, reduce effectiveness
            base -= 15;
        }

        if (base < 0) {
            base = 0;
        } else if (base > 100) {
            base = 100;
        }
        this.effectivenessScore = base;
    }
}
