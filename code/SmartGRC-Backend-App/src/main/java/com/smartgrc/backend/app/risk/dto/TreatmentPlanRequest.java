package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.TreatmentStatus;

import java.time.LocalDate;

public record TreatmentPlanRequest(
        String title,
        String description,
        Long assignedToId,
        LocalDate startDate,
        LocalDate dueDate,
        TreatmentStatus status,
        String remarks
) {}
