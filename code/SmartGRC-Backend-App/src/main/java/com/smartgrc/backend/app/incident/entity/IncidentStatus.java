package com.smartgrc.backend.app.incident.entity;

public enum IncidentStatus {
    NEW,
    IN_PROGRESS,
    CONTAINED,  // UC-I2: Status after containment actions
    RESOLVED,
    CLOSED,
    OPEN,
    REJECTED
}
