package com.smartgrc.backend.app.audit.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * UC-U2: Request for creating/updating audit engagement.
 */
@Data
public class EngagementRequest {
    private String name;
    private String description;
    private Long programId; // Scope by program
    private Long standardId; // Scope by standard
    private String scopeDescription; // Free-text scope
    private Long ownerId; // UC-U2: Mandatory owner
    private LocalDate plannedStartDate;
    private LocalDate plannedEndDate;
    private List<Long> teamMemberIds; // Team members
    private List<Long> controlIds; // UC-U1: In-scope controls
}

