package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.TestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC-U1: Response for audit control.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditControlResponse {
    private Long id;
    private Long auditId;
    private Long controlId;
    private String controlCode;
    private String controlName;
    private String testObjective;
    private TestStatus testStatus;
    private Boolean isInScope;
}

