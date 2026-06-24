package com.smartgrc.backend.app.system.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigChangeLogResponse {
    private Long id;
    private Long settingId;
    private String settingKey;
    private String oldValue;
    private String newValue;
    private Instant changedAt;
    private Long changedById;
    private String changedByUsername;
    private String changeReason;
    private Boolean requiresRestart;
    private Boolean restartApplied;
}

