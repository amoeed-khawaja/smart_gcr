package com.smartgrc.backend.app.audit.dto;

import com.smartgrc.backend.app.audit.entity.ActionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * UC-U4: Response for action status history.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActionStatusHistoryResponse {
    private Long id;
    private Long actionItemId;
    private ActionStatus previousStatus;
    private ActionStatus newStatus;
    private Integer previousProgress;
    private Integer newProgress;
    private String notes;
    private Long changedById;
    private String changedByUsername;
    private Instant changedAt;
}

