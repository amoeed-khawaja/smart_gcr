package com.smartgrc.backend.app.risk.controller;

import com.smartgrc.backend.app.risk.dto.RiskApprovalRequest;
import com.smartgrc.backend.app.risk.dto.RiskApprovalResponse;
import com.smartgrc.backend.app.risk.service.RiskApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risks")
@RequiredArgsConstructor
public class RiskApprovalController {

    private final RiskApprovalService approvalService;

    @PostMapping("/{riskId}/approve")
    public ResponseEntity<RiskApprovalResponse> approve(
            @PathVariable Long riskId,
            @RequestParam Long approverId,
            @RequestBody RiskApprovalRequest request) {

        return ResponseEntity.ok(
                approvalService.approveRisk(riskId, approverId, request)
        );
    }
}
