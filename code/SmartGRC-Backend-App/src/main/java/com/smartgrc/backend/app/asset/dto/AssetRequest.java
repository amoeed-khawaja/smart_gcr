package com.smartgrc.backend.app.asset.dto;

import com.smartgrc.backend.app.asset.entity.AssetStatus;
import com.smartgrc.backend.app.asset.entity.AssetType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AssetRequest {
    private String code;
    private String name;
    private String description;
    private AssetType type;
    private AssetStatus status;
    private Long classificationId;
    private Long ownerId;
    private String businessUnit;
    private String location;
    private String vendor;
    private String version;
    private String ipAddress;
    private String hostname;
    private String operatingSystem;
    private LocalDate acquisitionDate;
    private LocalDate retirementDate;
    private LocalDate lastUpdatedDate;
    private LocalDate nextReviewDate;
    private String criticality;
    private String confidentialityLevel;
    private String integrityLevel;
    private String availabilityLevel;
    private String notes;
}

