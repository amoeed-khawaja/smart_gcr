package com.smartgrc.backend.app.policy.workflow.service;

import com.smartgrc.backend.app.policy.workflow.dto.WorkflowHistoryDTO;
import com.smartgrc.backend.app.policy.workflow.dto.WorkflowRequestDTO;

import java.util.List;

public interface PolicyWorkflowService {

    void performWorkflowAction(Long policyId, WorkflowRequestDTO request, String username);

    List<WorkflowHistoryDTO> getWorkflowHistory(Long policyId);
}
