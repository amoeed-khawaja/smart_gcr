package com.smartgrc.backend.app.policy.entity;

public enum PolicyVersionStatus {
    DRAFT,
    PENDING_APPROVAL,  // UC-Y1: Submitted for approval
    APPROVED,
    PUBLISHED,         // UC-Y1: Published to portal
    ARCHIVED,
    RETIRED            // UC-Y1: Retired
}
