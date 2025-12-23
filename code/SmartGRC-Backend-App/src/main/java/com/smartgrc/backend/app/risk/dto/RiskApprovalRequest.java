package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.ApprovalDecision;
import lombok.Data;

@Data
public class RiskApprovalRequest {
    private ApprovalDecision decision;
    private String remarks;
}
