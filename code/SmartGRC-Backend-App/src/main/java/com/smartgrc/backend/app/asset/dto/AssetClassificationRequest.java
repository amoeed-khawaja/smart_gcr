package com.smartgrc.backend.app.asset.dto;

import lombok.Data;

@Data
public class AssetClassificationRequest {
    private String name;
    private String description;
    private Integer level;
    private Boolean requiresEncryption;
    private Boolean requiresAccessControl;
    private Boolean isActive;
}

