package com.smartgrc.backend.app.audit.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * UC-U4: Request for creating/updating action item.
 */
@Data
public class ActionItemRequest {
    private String title;
    private String description;
    private Long ownerId; // UC-U4: Mandatory owner
    private LocalDate dueDate; // UC-U4: Due date
    private Integer progressPercentage; // UC-U4: Progress (0-100)
    private String progressNotes;
    private String projectReference; // UC-U4: Link to improvement project
    private Boolean requiresVerification; // UC-U4: Whether closure requires verification
}

