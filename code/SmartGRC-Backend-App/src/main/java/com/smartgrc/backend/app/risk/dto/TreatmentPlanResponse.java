package com.smartgrc.backend.app.risk.dto;

import com.smartgrc.backend.app.risk.entity.TreatmentStatus;

import java.time.LocalDate;

public record TreatmentPlanResponse(
        Long id,
        Long riskId,
        String title,
        String description,
        Long assignedToId,
        String assignedToUsername,
        LocalDate startDate,
        LocalDate dueDate,
        TreatmentStatus status,
        String remarks
) {}
