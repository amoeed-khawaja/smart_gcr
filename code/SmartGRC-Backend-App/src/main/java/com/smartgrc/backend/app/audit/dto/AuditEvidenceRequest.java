package com.smartgrc.backend.app.audit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AuditEvidenceRequest {

    @NotBlank
    private String title;

    private String description;
    private String evidenceType;
    private String location;
    private LocalDate receivedDate;

    private Long providedByUserId;

    // UC-U3: Evidence validation fields
    private Long fileSize; // File size in bytes
    private String fileType; // MIME type or file extension
    private String fileName; // Original file name
}
