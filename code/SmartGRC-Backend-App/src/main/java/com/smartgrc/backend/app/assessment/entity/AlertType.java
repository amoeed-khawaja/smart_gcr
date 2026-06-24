package com.smartgrc.backend.app.assessment.entity;

/**
 * UC-M4: Types of expiry alerts.
 */
public enum AlertType {
    EXPIRING_SOON,      // Exception expiring within threshold (e.g., 30 days)
    EXPIRED,            // Exception has expired
    RENEWAL_REQUIRED    // Exception renewal required
}

