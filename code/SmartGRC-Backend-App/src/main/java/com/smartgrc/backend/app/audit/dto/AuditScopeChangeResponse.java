package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.AuditScopeChange;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AuditScopeChangeResponse {
    private Long id;
    private Long auditId;
    private String auditCode;
    private String auditTitle;
    private String originalScope;
    private String proposedScope;
    private String justification;
    private Long requestedById;
    private String requestedByUsername;
    private Long approverId;
    private String approverUsername;
    private AuditScopeChange.ScopeChangeStatus status;
    private AuditScopeChange.ScopeChangeDecision decision;
    private String decisionComments;
    private Instant requestedAt;
    private Instant decisionDate;
    private Instant dueDate;
    private Instant createdAt;
    private Instant updatedAt;
}

