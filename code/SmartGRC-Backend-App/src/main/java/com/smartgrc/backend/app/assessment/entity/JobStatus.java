package com.smartgrc.backend.app.assessment.entity;

/**
 * UC-M5: Status of report generation job.
 */
public enum JobStatus {
    PENDING,     // Job queued
    PROCESSING,  // Job in progress
    COMPLETED,   // Job completed successfully
    FAILED       // Job failed
}

