package com.smartgrc.backend.app.policy.workflow.dto;

import com.smartgrc.backend.app.policy.workflow.PolicyWorkflowAction;
import lombok.Data;

@Data
public class WorkflowRequestDTO {
    private PolicyWorkflowAction action;
    private String comment;
}
