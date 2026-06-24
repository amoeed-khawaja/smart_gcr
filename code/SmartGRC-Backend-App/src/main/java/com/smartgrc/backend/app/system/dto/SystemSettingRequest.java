package com.smartgrc.backend.app.system.dto;

import lombok.Data;

@Data
public class SystemSettingRequest {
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
}

