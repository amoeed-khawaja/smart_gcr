package com.smartgrc.backend.app.policy.entity;

public enum PolicyStatus {
    DRAFT,
    PENDING_APPROVAL,  // UC-Y1: Submitted for approval
    UNDER_REVIEW,
    APPROVED,
    PUBLISHED,         // UC-Y1: Published to portal
    RETIRED
}
