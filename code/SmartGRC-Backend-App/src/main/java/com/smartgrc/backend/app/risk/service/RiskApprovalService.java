package com.smartgrc.backend.app.risk.service;

import com.smartgrc.backend.app.risk.dto.RiskApprovalRequest;
import com.smartgrc.backend.app.risk.dto.RiskApprovalResponse;

public interface RiskApprovalService {
    RiskApprovalResponse approveRisk(
            Long riskId,
            Long approverId,
            RiskApprovalRequest request);
}
