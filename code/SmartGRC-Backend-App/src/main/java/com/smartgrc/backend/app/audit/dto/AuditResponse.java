package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.AuditStatus;
import com.smartgrc.backend.app.audit.entity.AuditType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditResponse {

    private Long id;
    private String code;
    private String title;
    private String description;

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
    private String leadAuditorUsername;

    private Long auditeeOwnerId;
    private String auditeeOwnerUsername;

    private Set<Long> teamMemberIds;
    private Set<String> teamMemberUsernames;

    private List<AuditFindingSummary> findings;

    // UC-U1: Lock status
    private Boolean isLocked;
    private Instant lockedAt;
    private String lockedByUsername;

    // UC-U2: Engagement link
    private Long engagementId;
    private String engagementName;

    private Instant createdAt;
    private Instant updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuditFindingSummary {
        private Long id;
        private String referenceCode;
        private String clauseRef;
        private String type;
        private String status;
        private String statement;
        private LocalDate targetClosureDate;
        private LocalDate actualClosureDate;
    }
}
