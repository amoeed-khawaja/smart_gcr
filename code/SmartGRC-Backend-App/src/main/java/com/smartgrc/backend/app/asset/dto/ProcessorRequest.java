package com.smartgrc.backend.app.asset.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ProcessorRequest {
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
}

