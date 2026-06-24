package com.smartgrc.backend.app.asset.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataFlowResponse {
    private Long id;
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
    private String processOwnerUsername;
    private List<DataFlowNodeResponse> nodes;
    private List<ProcessorResponse> processors;
    private Instant createdAt;
    private Instant updatedAt;
}

