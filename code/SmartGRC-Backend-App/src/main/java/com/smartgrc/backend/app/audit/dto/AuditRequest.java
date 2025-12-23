package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.AuditStatus;
import com.smartgrc.backend.app.audit.entity.AuditType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class AuditRequest {

    @NotBlank
    private String code;

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private AuditType type;

    private AuditStatus status;

    private String scope;
    private String objectives;
    private String criteria;
    private String standard;

    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;

    private LocalDate actualStartDate;
    private LocalDate actualEndDate;

    private Long leadAuditorId;
    private Long auditeeOwnerId;

    private Set<Long> teamMemberIds;
}
