package com.smartgrc.backend.app.policy.workflow.dto;

import com.smartgrc.backend.app.policy.workflow.PolicyWorkflowAction;
import com.smartgrc.backend.app.policy.workflow.PolicyWorkflowState;
import lombok.Data;

import java.time.Instant;
@Data
public class WorkflowHistoryDTO {
    private Long id;
    private Long policyId;
    private PolicyWorkflowAction action;
    private PolicyWorkflowState fromState;
    private PolicyWorkflowState toState;
    private String comment;
    private String performedBy;
    private Instant performedAt;
}
