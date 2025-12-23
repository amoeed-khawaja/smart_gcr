package com.smartgrc.backend.app.program.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class ProgramRequest {
    private String name;
    private String description;
    private Long ownerId;      // User id
    private String status;     // DRAFT / ACTIVE / INACTIVE
    private LocalDate startDate;
    private String targetMaturity;
    private Set<Long> standardIds; // optional initial mapping to standards
}
