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
public class SystemSettingResponse {
    private Long id;
    private String key;
    private String value;
    private String description;
    private String category;
    private String dataType;
    private String defaultValue;
    private Boolean isEncrypted;
    private Boolean requiresRestart;
    private Boolean requiresSuperAdmin;
    private String validationRule;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}

