package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.AuditScopeChange;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScopeChangeApprovalRequest {
    @NotNull
    private AuditScopeChange.ScopeChangeDecision decision; // APPROVE, REJECT, REQUEST_CHANGES
    
    private String comments; // Approval/rejection comments
}

