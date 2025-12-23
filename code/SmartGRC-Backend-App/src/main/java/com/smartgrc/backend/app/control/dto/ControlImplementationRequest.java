package com.smartgrc.backend.app.control.dto;

import com.smartgrc.backend.app.control.entity.ControlEnums.ImplementationStatus;
import lombok.Data;

@Data
public class ControlImplementationRequest {

    private String name;
    private String description;
    private String relatedAssets;      // text for now
    private Long ownerId;             // Implementation Owner
    private ImplementationStatus status;
    private String evidenceLinks;     // comma-separated or JSON string
}
