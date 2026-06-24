package com.smartgrc.backend.app.integration.entity;

/**
 * UC-X2: Sync job status
 */
public enum SyncJobStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED,
    RETRYING,
    CANCELLED
}

