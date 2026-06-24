package com.smartgrc.backend.app.asset.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class DataFlowRequest {
    private String code;
    private String name;
    private String description;
    private String purpose;
    private String legalBasis;
    private String dataCategories;
    private Integer retentionPeriodDays;
    private Boolean requiresReview;
    private LocalDate lastReviewDate;
    private LocalDate nextReviewDate;
    private String status;
    private Long processOwnerId;
    private List<DataFlowNodeRequest> nodes;
    private List<ProcessorRequest> processors;
}

