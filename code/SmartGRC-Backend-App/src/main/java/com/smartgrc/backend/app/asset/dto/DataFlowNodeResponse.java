package com.smartgrc.backend.app.asset.dto;

import com.smartgrc.backend.app.asset.entity.DataFlowNodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataFlowNodeResponse {
    private Long id;
    private DataFlowNodeType nodeType;
    private Long assetId;
    private String assetName;
    private String referenceName;
    private String referenceType;
    private String description;
    private Integer sequenceOrder;
    private String dataProcessed;
    private String processingPurpose;
}

