package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.EngagementStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * UC-U2: Response for audit engagement.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EngagementResponse {
    private Long id;
    private String name;
    private String description;
    private EngagementStatus status;

    private Long programId;
    private String programName;
    private Long standardId;
    private String standardName;
    private String scopeDescription;

    private Long ownerId;
    private String ownerUsername;

    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;

    private Set<Long> teamMemberIds;
    private Set<String> teamMemberUsernames;

    private List<Long> controlIds;
    private List<String> controlCodes;

    private Long auditId; // Link to audit execution

    private Instant createdAt;
    private Instant updatedAt;
}

