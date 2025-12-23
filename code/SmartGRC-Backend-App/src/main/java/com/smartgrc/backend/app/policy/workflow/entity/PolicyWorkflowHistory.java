package com.smartgrc.backend.app.policy.workflow.entity;

import com.smartgrc.backend.app.policy.entity.Policy;
import com.smartgrc.backend.app.policy.workflow.PolicyWorkflowAction;
import com.smartgrc.backend.app.policy.workflow.PolicyWorkflowState;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "policy_workflow_history")
@Data
public class PolicyWorkflowHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", length = 50)
    private PolicyWorkflowAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_state", length = 50)
    private PolicyWorkflowState fromState;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_state", length = 50)
    private PolicyWorkflowState toState;

    @Column(name = "comment", length = 2000)
    private String comment;

    @Column(name = "performed_by", length = 255)
    private String performedBy;

    @Column(name = "performed_at", nullable = false)
    private Instant performedAt;

}
