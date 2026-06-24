package com.smartgrc.backend.app.asset.dto;

import com.smartgrc.backend.app.asset.entity.AssetLinkType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetLinkResponse {
    private Long id;
    private Long assetId;
    private String assetCode;
    private String assetName;
    private AssetLinkType linkType;
    private Long linkedEntityId;
    private String linkedEntityCode;
    private String linkedEntityTitle;
    private String notes;
    private String relationshipType;
    private Boolean isActive;
    private Boolean assetWasRetired;
    private LocalDate assetRetirementDate;
    private Instant createdAt;
    private Instant updatedAt;
}

