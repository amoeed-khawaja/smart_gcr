package com.smartgrc.backend.app.asset.dto;

import com.smartgrc.backend.app.asset.entity.DataFlowNodeType;
import lombok.Data;

@Data
public class DataFlowNodeRequest {
    private DataFlowNodeType nodeType;
    private Long assetId;
    private String referenceName;
    private String referenceType;
    private String description;
    private Integer sequenceOrder;
    private String dataProcessed;
    private String processingPurpose;
}

