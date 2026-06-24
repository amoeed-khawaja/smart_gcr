package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.ActionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * UC-U4: Response for action item.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionItemResponse {
    private Long id;
    private Long findingId;
    private String findingReferenceCode;

    private String title;
    private String description;
    private ActionStatus status;
    private Integer progressPercentage; // UC-U4: Progress (0-100)
    private String progressNotes;

    private Long ownerId;
    private String ownerUsername;

    private LocalDate dueDate;
    private LocalDate completedDate;

    private String projectReference; // UC-U4: Link to improvement project

    private Boolean requiresVerification; // UC-U4: Whether closure requires verification
    private Long verifiedById;
    private String verifiedByUsername;
    private Instant verifiedAt;

    private Boolean isOverdue; // UC-U4: Overdue flag

    private Instant createdAt;
    private Instant updatedAt;
}

