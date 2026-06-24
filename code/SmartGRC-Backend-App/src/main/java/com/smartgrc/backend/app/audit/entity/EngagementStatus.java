package com.smartgrc.backend.app.audit.entity;

/**
 * UC-U2: Status of audit engagement.
 */
public enum EngagementStatus {
    PLANNED,        // Engagement planned
    SCHEDULED,      // Engagement scheduled
    IN_PROGRESS,    // Engagement in progress
    COMPLETED,      // Engagement completed
    CANCELLED       // Engagement cancelled
}

