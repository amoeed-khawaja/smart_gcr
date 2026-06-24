package com.smartgrc.backend.app.asset.dto;

import com.smartgrc.backend.app.asset.entity.AssetLinkType;
import lombok.Data;

@Data
public class AssetLinkRequest {
    private Long assetId;
    private AssetLinkType linkType;
    private Long linkedEntityId;
    private String linkedEntityCode;
    private String linkedEntityTitle;
    private String notes;
    private String relationshipType;
}

