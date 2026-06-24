package com.smartgrc.backend.app.audit.entity;

/**
 * UC-U4: Status of corrective action item.
 */
public enum ActionStatus {
    OPEN,           // Action opened
    IN_PROGRESS,    // Action in progress
    COMPLETED,      // Action completed (awaiting verification if required)
    VERIFIED,       // Action verified by auditor
    CLOSED,         // Action closed
    OVERDUE         // Action overdue
}

