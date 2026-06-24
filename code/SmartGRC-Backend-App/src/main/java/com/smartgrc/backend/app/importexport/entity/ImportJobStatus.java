package com.smartgrc.backend.app.importexport.entity;

/**
 * UC-X1: Import job status
 */
public enum ImportJobStatus {
    PENDING,
    MAPPING,
    VALIDATING,
    RUNNING,
    COMPLETED,
    FAILED,
    PARTIALLY_COMPLETED,
    CANCELLED
}

