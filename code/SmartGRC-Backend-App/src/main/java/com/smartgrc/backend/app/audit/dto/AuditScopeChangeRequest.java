package com.smartgrc.backend.app.audit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditScopeChangeRequest {
    @NotBlank
    private String proposedScope;
    
    @NotBlank
    private String justification;
    
    @NotNull
    private Long approverId; // Who should approve the scope change
}

