package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.ActionItemAlert;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ActionItemAlertResponse {
    private Long id;
    private Long actionItemId;
    private String actionItemTitle;
    private ActionItemAlert.AlertType alertType;
    private String message;
    private ActionItemAlert.AlertStatus status;
    private Long recipientId;
    private String recipientUsername;
    private Instant triggeredAt;
    private Instant acknowledgedAt;
    private Instant resolvedAt;
    private String resolutionNotes;
    private Instant createdAt;
    private Instant updatedAt;
}

