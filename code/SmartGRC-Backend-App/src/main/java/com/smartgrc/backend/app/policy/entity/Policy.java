package com.smartgrc.backend.app.policy.entity;

import com.smartgrc.backend.app.common.model.BaseAuditEntity;
import com.smartgrc.backend.app.compliance.entity.ComplianceRequirement;
import com.smartgrc.backend.app.policy.workflow.PolicyWorkflowState;
import com.smartgrc.backend.app.risk.entity.Risk;
import com.smartgrc.backend.app.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String title;

    @Column(length = 2000)
    private String description;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private PolicyCategory category;

    @Enumerated(EnumType.STRING)
    private PolicyStatus status;

    private Integer currentVersionNumber;

    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    // ---------------- GRC RELATIONS ----------------

    @Enumerated(EnumType.STRING)
    @Column(name = "workflow_state", length = 50)
    private PolicyWorkflowState workflowState = PolicyWorkflowState.DRAFT;


    @ManyToMany
    @JoinTable(
            name = "policy_risks",
            joinColumns = @JoinColumn(name = "policy_id"),
            inverseJoinColumns = @JoinColumn(name = "risk_id")
    )
    private Set<Risk> risks = new HashSet<>();


    @ManyToMany
    @JoinTable(
            name = "policy_compliance_requirements",
            joinColumns = @JoinColumn(name = "policy_id"),
            inverseJoinColumns = @JoinColumn(name = "compliance_req_id")
    )
    private Set<ComplianceRequirement> complianceRequirements = new HashSet<>();


    // ---------------- CONSTRUCTOR USED IN SEEDER ----------------
    public Policy(String code,
                  String title,
                  String description,
                  PolicyCategory category,
                  User owner) {

        this.code = code;
        this.title = title;
        this.description = description;
        this.category = category;
        this.owner = owner;

        this.status = PolicyStatus.DRAFT;
        this.currentVersionNumber = 1;
    }
}
