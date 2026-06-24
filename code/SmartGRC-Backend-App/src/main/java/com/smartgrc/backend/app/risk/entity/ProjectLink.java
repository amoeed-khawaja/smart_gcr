package com.smartgrc.backend.app.risk.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * UC-R6: Links projects/actions to risks when treatment type is MITIGATE.
 */
@Entity(name = "RiskProjectLink")
@Table(name = "risk_project_links")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectLink extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "risk_id")
    private Risk risk;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "treatment_decision_id")
    private RiskTreatmentDecision treatmentDecision;

    @Column(length = 255, nullable = false)
    private String projectName; // Name of the project/action

    @Column(columnDefinition = "TEXT")
    private String description; // Project description

    @Column(length = 100)
    private String projectReference; // External project ID or reference

    @Column(length = 50)
    private String status; // e.g., "PLANNED", "IN_PROGRESS", "COMPLETED", "CANCELLED"

    @Column(length = 255)
    private String owner; // Project owner name or reference

    @Column(length = 500)
    private String linkUrl; // URL to project management system (Jira, etc.)
}

