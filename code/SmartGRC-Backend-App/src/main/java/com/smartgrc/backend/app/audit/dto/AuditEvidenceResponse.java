package com.smartgrc.backend.app.audit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEvidenceResponse {

    private Long id;
    private Long findingId;

    private String title;
    private String description;
    private String evidenceType;
    private String location;
    private LocalDate receivedDate;

    private Long providedByUserId;
    private String providedByUsername;

    private Instant createdAt;
    private Instant updatedAt;
}
