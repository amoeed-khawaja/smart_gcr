package com.smartgrc.backend.app.policy.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PolicySearchRequest {

    private String text;         // keyword search
    private Long categoryId;     // filter: category
    private String status;       // filter: ACTIVE, DRAFT, RETIRED
    private Boolean active;      // filter: enabled/disabled

    private LocalDate effectiveFromStart;
    private LocalDate effectiveFromEnd;

    private Long ownerId;        // filter: createdBy user

    private int page = 0;
    private int size = 10;

    private String sortBy = "createdAt";
    private String direction = "DESC";
}
