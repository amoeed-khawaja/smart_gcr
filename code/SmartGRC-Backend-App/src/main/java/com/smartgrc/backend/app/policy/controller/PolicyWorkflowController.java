package com.smartgrc.backend.app.policy.controller;

import com.smartgrc.backend.app.policy.workflow.dto.WorkflowHistoryDTO;
import com.smartgrc.backend.app.policy.workflow.dto.WorkflowRequestDTO;
import com.smartgrc.backend.app.policy.workflow.service.PolicyWorkflowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies/{policyId}/workflow")
public class PolicyWorkflowController {

    private final PolicyWorkflowService workflowService;

    public PolicyWorkflowController(PolicyWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping("/action")
    public ResponseEntity<String> performAction(
            @PathVariable Long policyId,
            @RequestBody WorkflowRequestDTO request) {

        workflowService.performWorkflowAction(policyId, request, "system-user"); // later use JWT username
        return ResponseEntity.ok("Workflow action performed successfully.");
    }

    @GetMapping("/history")
    public ResponseEntity<List<WorkflowHistoryDTO>> getHistory(
            @PathVariable Long policyId) {
        return ResponseEntity.ok(workflowService.getWorkflowHistory(policyId));
    }
}
