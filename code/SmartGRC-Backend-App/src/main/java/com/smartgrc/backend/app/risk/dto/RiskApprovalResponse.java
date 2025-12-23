package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.ApprovalDecision;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RiskApprovalResponse {
    private Long approvalId;
    private String approver;
    private ApprovalDecision decision;
    private String remarks;
    private LocalDateTime decisionDate;
}
