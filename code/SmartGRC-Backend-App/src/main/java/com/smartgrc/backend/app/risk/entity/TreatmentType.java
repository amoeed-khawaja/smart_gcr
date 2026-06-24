package com.smartgrc.backend.app.risk.entity;

/**
 * UC-R1: Risk treatment type selection.
 */
public enum TreatmentType {
    ACCEPT,      // Accept the risk
    MITIGATE,    // Reduce the risk through controls
    TRANSFER,    // Transfer risk (e.g., insurance)
    AVOID        // Avoid the risk (e.g., stop the activity)
}

