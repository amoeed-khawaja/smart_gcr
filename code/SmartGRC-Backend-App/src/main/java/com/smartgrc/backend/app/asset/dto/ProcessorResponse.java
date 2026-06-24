package com.smartgrc.backend.app.asset.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessorResponse {
    private Long id;
    private Long dataFlowId;
    private String name;
    private String organization;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private String processingPurpose;
    private String dataCategories;
    private String contractReference;
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private Boolean isSubProcessor;
    private String location;
    private String complianceCertifications;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

