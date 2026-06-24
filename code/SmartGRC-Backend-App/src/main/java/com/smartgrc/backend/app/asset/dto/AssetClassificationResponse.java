package com.smartgrc.backend.app.asset.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetClassificationResponse {
    private Long id;
    private String name;
    private String description;
    private Integer level;
    private Boolean requiresEncryption;
    private Boolean requiresAccessControl;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

