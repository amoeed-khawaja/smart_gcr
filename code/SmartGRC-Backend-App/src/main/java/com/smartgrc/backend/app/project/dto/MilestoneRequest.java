package com.smartgrc.backend.app.project.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MilestoneRequest {
    private String name;
    private String description;
    private LocalDate targetDate;
    private Integer sequenceOrder;
}

