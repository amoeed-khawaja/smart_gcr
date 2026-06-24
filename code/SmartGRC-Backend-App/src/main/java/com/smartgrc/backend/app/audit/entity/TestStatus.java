package com.smartgrc.backend.app.audit.entity;

/**
 * UC-U3: Status of audit test execution.
 */
public enum TestStatus {
    NOT_STARTED,    // Test not started
    IN_PROGRESS,    // Test in progress
    COMPLETED,      // Test completed
    PENDING,        // Test pending (evidence unavailable)
    DEFERRED        // Test deferred
}

